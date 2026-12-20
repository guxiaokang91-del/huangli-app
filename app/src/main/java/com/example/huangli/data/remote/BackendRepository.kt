package com.example.huangli.data.remote

import android.content.Context
import android.os.Build
import androidx.core.content.edit
import com.example.huangli.BuildConfig
import com.example.huangli.backup.CloudBackupScheduler
import com.example.huangli.data.local.DailyRecordsRepository
import com.example.huangli.data.local.ElectionFavoritesRepository
import com.example.huangli.data.local.PersonalizationRepository
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.reminder.ReminderScheduler
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BackendRepository(
    context: Context,
    private val personalization: PersonalizationRepository,
    private val dailyRecords: DailyRecordsRepository,
    private val electionFavorites: ElectionFavoritesRepository? = null,
) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val tokenStore = SecureTokenStore(appContext)
    private val telemetry = AppTelemetry(appContext)
    private val baseUrl = BuildConfig.BACKEND_URL.trimEnd('/')
    private val refreshLock = Any()
    private val mutableState = MutableStateFlow(CloudState())
    private val mutableRemoteContent = MutableStateFlow(RemoteContentState())

    val state: StateFlow<CloudState> = mutableState.asStateFlow()
    val remoteContent: StateFlow<RemoteContentState> = mutableRemoteContent.asStateFlow()

    init {
        migrateLegacyTokens()
        mutableState.value = loadState()
        if (mutableState.value.isLoggedIn) CloudBackupScheduler.schedule(appContext)
    }

    suspend fun register(
        account: String,
        password: String,
        displayName: String,
        gender: BaziGender? = null,
        birthYear: Int? = null,
        birthMonth: Int? = null,
        occupation: String? = null,
        hobbies: List<String> = emptyList(),
    ) = withContext(Dispatchers.IO) {
        val existingProfile = personalization.state.value.personalBirthProfile
        val effectiveGender = gender ?: existingProfile?.gender
        val birthDateStr = when {
            existingProfile != null && (birthYear == null || (existingProfile.solarDate.year == birthYear && existingProfile.solarDate.monthValue == birthMonth)) ->
                existingProfile.solarDate.toString()
            birthYear != null && birthMonth != null ->
                "%04d-%02d-01".format(java.util.Locale.US, birthYear, birthMonth)
            else -> null
        }
        val body = JSONObject()
            .put("account", account.trim())
            .put("password", password)
            .put("displayName", displayName.trim())
            .put("device", deviceJson())
        effectiveGender?.let { body.put("gender", it.name) }
        occupation?.trim()?.takeIf { it.isNotBlank() }?.let { body.put("occupation", it.take(64)) }
        if (hobbies.isNotEmpty()) {
            body.put("hobbies", hobbies.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString("、").take(255))
        }
        if (birthDateStr != null) {
            body.put("calendarType", existingProfile?.enteredDate?.calendar?.name ?: "SOLAR")
            body.put("birthDate", birthDateStr)
            existingProfile?.let {
                body.put("birthHour", it.birthHour)
                body.put("birthMinute", it.birthMinute)
            }
        }
        val data = requestRaw("POST", "/api/v1/auth/register", body) as JSONObject
        saveSession(data.getJSONObject("user"), data.getJSONObject("tokens"))
        effectiveGender?.let { personalization.setDefaultGender(it) }
        if (displayName.isNotBlank() && personalization.state.value.displayName.isBlank()) {
            personalization.setDisplayName(displayName.trim())
        }
        occupation?.trim()?.takeIf { it.isNotBlank() }?.let { personalization.setOccupation(it) }
        if (hobbies.isNotEmpty()) personalization.setHobbies(hobbies)
        ensureDeviceBlocking()
        runCatching { syncProfileBlocking() }
        CloudBackupScheduler.schedule(appContext)
    }

    suspend fun login(account: String, password: String) = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("account", account.trim())
            .put("password", password)
            .put("device", deviceJson())
        val data = requestRaw("POST", "/api/v1/auth/login", body) as JSONObject
        val userObj = data.getJSONObject("user")
        saveSession(userObj, data.getJSONObject("tokens"))
        val serverName = userObj.optString("displayName", "").trim()
        if (serverName.isNotBlank() && personalization.state.value.displayName.isBlank()) {
            personalization.setDisplayName(serverName)
        }
        val serverOcc = userObj.optString("occupation", "").trim()
        if (serverOcc.isNotBlank() && personalization.state.value.occupation.isBlank()) {
            personalization.setOccupation(serverOcc)
        }
        val serverHobbies = userObj.optString("hobbies", "").trim()
        if (serverHobbies.isNotBlank() && personalization.state.value.hobbies.isEmpty()) {
            personalization.setHobbies(serverHobbies.split("、", ",", "，", "|").map { it.trim() }.filter { it.isNotBlank() })
        }
        ensureDeviceBlocking()
        runCatching { syncProfileBlocking() }
        CloudBackupScheduler.schedule(appContext)
    }

    /** 将本机个人资料（称呼、性别、职业、爱好、出生资料）实时同步到云端服务器。 */
    suspend fun syncProfileIfLoggedIn(): Boolean = withContext(Dispatchers.IO) {
        if (!mutableState.value.isLoggedIn) return@withContext false
        runCatching {
            syncProfileBlocking()
            true
        }.getOrDefault(false)
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject().put("refreshToken", refreshToken())
            requestAuthenticated("POST", "/api/v1/auth/logout", body)
        }
        clearSession(cancelWork = true)
    }

    /** App 跨天从后台切回前台时补报一次当日活跃（按渠道统计日活）。 */
    suspend fun reportDailyActiveIfNeeded() {
        if (telemetry.needsDailyPing()) refreshPublicContent()
    }

    /** 上报前台使用时长（秒），用于后台每日使用时长与人群画像统计。 */
    suspend fun reportUsageDuration(deltaSeconds: Long = 0L) = withContext(Dispatchers.IO) {
        if (deltaSeconds > 0L) telemetry.addPendingUsageSeconds(deltaSeconds)
        val (day, pending) = telemetry.peekPendingUsage() ?: return@withContext
        if (pending < 3L) return@withContext
        runCatching {
            val token = accessToken().takeIf { it.isNotBlank() }
            requestRaw(
                "POST",
                "/api/v1/public/usage",
                JSONObject().put("day", day).put("durationSeconds", pending),
                accessToken = token,
            )
            telemetry.clearPendingUsage(pending)
        }
    }

    suspend fun refreshPublicContent() = withContext(Dispatchers.IO) {
        mutableRemoteContent.value = mutableRemoteContent.value.copy(loading = true, error = null)
        try {
            runCatching { telemetry.ensureInstallReferrer() }
            val data = requestRaw(
                "GET",
                "/api/v1/public/bootstrap?platform=ANDROID&versionCode=${BuildConfig.VERSION_CODE}" +
                    "&channel=${telemetry.channel}",
            ) as JSONObject
            telemetry.markPinged()
            runCatching { reportUsageDuration(0L) }
            val ads = data.optJSONObject("ads") ?: JSONObject()
            mutableRemoteContent.value = RemoteContentState(
                version = data.optJSONObject("version")?.let(::parseVersion),
                splashAds = parseAds(ads.optJSONArray("splash")),
                fixedAds = parseAds(ads.optJSONArray("fixed")),
                allianceAds = parseAds(ads.optJSONArray("alliance")),
                announcements = parseAnnouncements(data.optJSONArray("announcements")),
            )
        } catch (error: Exception) {
            mutableRemoteContent.value = RemoteContentState(error = error.message ?: "后台内容读取失败")
        }
    }

    /** 判断本机是否已有记事、记账、八字档案或择吉收藏等有效用户数据，用于防止新装空白设备自动覆盖/挤掉云端历史备份。 */
    fun hasMeaningfulLocalData(): Boolean {
        val records = dailyRecords.state.value
        val personal = personalization.state.value
        val favs = electionFavorites?.state?.value.orEmpty()
        return records.notes.isNotEmpty() ||
            records.ledgerEntries.isNotEmpty() ||
            records.customLedgerBooks.isNotEmpty() ||
            records.initialAccountBalances.isNotEmpty() ||
            records.monthlyBudgetCents > 0L ||
            personal.savedBazi.isNotEmpty() ||
            personal.activeBazi != null ||
            favs.isNotEmpty()
    }

    /** 后台自动备份：若本机为空且云端已有历史备份，则跳过上传，避免空备份挤占 7 份历史名额。 */
    suspend fun autoBackupIfSafe(): Boolean = withContext(Dispatchers.IO) {
        if (!mutableState.value.isLoggedIn) return@withContext false
        if (!hasMeaningfulLocalData()) {
            val existing = runCatching { listBackups() }.getOrNull()
            if (existing == null || existing.isNotEmpty()) {
                return@withContext false
            }
        }
        backupNow("AUTO")
        true
    }

    suspend fun backupNow(source: String): CloudBackup = withContext(Dispatchers.IO) {
        requireLoggedIn()
        runCatching { syncProfileBlocking() }
        val deviceId = ensureDeviceBlocking()
        val payloadObj = JSONObject()
            .put("schemaVersion", BACKUP_SCHEMA_VERSION)
            .put("personalization", personalization.exportForBackup())
            .put("dailyRecords", dailyRecords.exportForBackup())
        electionFavorites?.let { payloadObj.put("electionFavorites", it.exportForBackup()) }
        val payloadJson = payloadObj.toString()
        val hash = sha256(payloadJson)
        val body = JSONObject()
            .put("source", source)
            .put("deviceId", deviceId)
            .put("schemaVersion", BACKUP_SCHEMA_VERSION)
            .put("payloadJson", payloadJson)
            .put("sha256", hash)
        val data = requestAuthenticated("POST", "/api/v1/backups", body) as JSONObject
        val created = data.optString("createdAt")
        preferences.edit { putString(KEY_LAST_BACKUP_AT, created) }
        mutableState.value = mutableState.value.copy(lastBackupAt = created)
        CloudBackup(
            id = data.getString("id"),
            source = data.optString("source", source),
            deviceName = Build.MODEL,
            byteSize = data.optLong("byteSize"),
            sha256 = data.optString("sha256", hash),
            createdAt = created,
        )
    }

    suspend fun listBackups(): List<CloudBackup> = withContext(Dispatchers.IO) {
        val data = requestAuthenticated("GET", "/api/v1/backups") as? JSONArray ?: JSONArray()
        buildList {
            repeat(minOf(data.length(), MAX_CLOUD_BACKUPS)) { index ->
                val item = data.getJSONObject(index)
                add(
                    CloudBackup(
                        id = item.getString("id"),
                        source = item.optString("source"),
                        deviceName = item.optString("device_name"),
                        byteSize = item.optLong("byte_size"),
                        sha256 = item.optString("sha256"),
                        createdAt = item.optString("created_at"),
                    ),
                )
            }
        }
    }

    suspend fun restoreBackup(id: String) = withContext(Dispatchers.IO) {
        val data = requestAuthenticated("GET", "/api/v1/backups/$id") as JSONObject
        if (!data.optBoolean("integrityVerified")) throw BackendException("云端备份完整性校验失败")
        val payload = data.optJSONObject("payload") ?: throw BackendException("备份内容格式不正确")
        val schema = payload.optInt("schemaVersion", 0)
        if (schema !in 1..BACKUP_SCHEMA_VERSION) throw BackendException("该备份版本暂不支持恢复")
        personalization.restoreFromBackup(
            payload.optJSONObject("personalization") ?: throw BackendException("备份缺少个人资料"),
        )
        dailyRecords.restoreFromBackup(
            payload.optJSONObject("dailyRecords") ?: throw BackendException("备份缺少记事和账目"),
        )
        electionFavorites?.restoreFromBackup(payload.optJSONArray("electionFavorites"))
        rescheduleLocalReminders()
    }

    suspend fun deleteBackup(id: String) = withContext(Dispatchers.IO) {
        requestAuthenticated("DELETE", "/api/v1/backups/$id")
    }

    suspend fun listDevices(): List<CloudDevice> = withContext(Dispatchers.IO) {
        val currentId = preferences.getString(KEY_DEVICE_ID, null)
        val data = requestAuthenticated("GET", "/api/v1/devices") as? JSONArray ?: JSONArray()
        buildList {
            repeat(data.length()) { index ->
                val item = data.getJSONObject(index)
                val id = item.getString("id")
                add(
                    CloudDevice(
                        id = id,
                        name = item.optString("device_name").ifBlank { "未命名设备" },
                        platform = item.optString("platform"),
                        appVersion = item.optString("app_version"),
                        lastActiveAt = item.optString("last_active_at"),
                        isCurrent = id == currentId,
                    ),
                )
            }
        }
    }

    suspend fun removeDevice(id: String) = withContext(Dispatchers.IO) {
        val currentId = preferences.getString(KEY_DEVICE_ID, null)
        requestAuthenticated("DELETE", "/api/v1/devices/$id")
        if (id == currentId) clearSession(cancelWork = true)
    }

    suspend fun changePassword(oldPassword: String, newPassword: String) = withContext(Dispatchers.IO) {
        requestAuthenticated(
            "POST",
            "/api/v1/me/password",
            JSONObject().put("oldPassword", oldPassword).put("newPassword", newPassword),
        )
        clearSession(cancelWork = true)
    }

    suspend fun deleteAccount(password: String) = withContext(Dispatchers.IO) {
        requestAuthenticated("DELETE", "/api/v1/me", JSONObject().put("password", password))
        clearSession(cancelWork = true)
    }

    private fun rescheduleLocalReminders() {
        val personal = personalization.state.value
        if (personal.dailyReminderEnabled) {
            ReminderScheduler.schedule(appContext, personal.reminderHour, personal.reminderMinute)
        }
        if (personal.directionWealthReminderEnabled && personal.directionWealthBazi != null) {
            ReminderScheduler.scheduleDirectionWealth(
                appContext,
                personal.directionWealthReminderHour,
                personal.directionWealthReminderMinute,
            )
        }
        dailyRecords.state.value.notes.forEach { ReminderScheduler.scheduleCalendarNote(appContext, it) }
    }

    private fun syncProfileBlocking() {
        val current = personalization.state.value
        val profile = current.personalBirthProfile
        val body = JSONObject()
            .put("displayName", current.displayName)
            .put("gender", profile?.gender?.name ?: current.defaultGender.name)
            .put("occupation", current.occupation)
            .put("hobbies", current.hobbies.joinToString("、"))
        if (profile != null) {
            body.put("calendarType", profile.enteredDate.calendar.name)
                .put("birthDate", profile.solarDate.toString())
                .put("birthHour", profile.birthHour)
                .put("birthMinute", profile.birthMinute)
        }
        requestAuthenticated("POST", "/api/v1/me", body)
    }

    private fun ensureDeviceBlocking(): String {
        preferences.getString(KEY_DEVICE_ID, null)?.takeIf { it.isNotBlank() }?.let { return it }
        val data = requestAuthenticated("POST", "/api/v1/devices", deviceJson()) as JSONObject
        return data.getString("id").also { id -> preferences.edit { putString(KEY_DEVICE_ID, id) } }
    }

    private fun deviceJson() = JSONObject()
        .put("deviceKey", deviceKey())
        .put("deviceName", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
        .put("platform", "ANDROID")
        .put("appVersion", BuildConfig.VERSION_NAME)
        .put("osVersion", "Android ${Build.VERSION.RELEASE}")
        .put("sdkInt", Build.VERSION.SDK_INT)
        .put("channel", telemetry.channel)
        .put("installId", telemetry.installId)
        .put("locale", java.util.Locale.getDefault().toLanguageTag())
        .put("timezone", java.util.TimeZone.getDefault().id)

    private fun deviceKey(): String {
        preferences.getString(KEY_DEVICE_KEY, null)?.let { return it }
        val generated = UUID.randomUUID().toString()
        preferences.edit { putString(KEY_DEVICE_KEY, generated) }
        return generated
    }

    private fun requestAuthenticated(method: String, path: String, body: JSONObject? = null): Any? {
        requireLoggedIn()
        val firstToken = accessToken()
        return try {
            requestRaw(method, path, body, firstToken)
        } catch (error: BackendException) {
            if (error.statusCode != HttpURLConnection.HTTP_UNAUTHORIZED) throw error
            synchronized(refreshLock) {
                val latestToken = accessToken()
                if (latestToken == firstToken) refreshTokensBlocking()
            }
            requestRaw(method, path, body, accessToken())
        }
    }

    private fun refreshTokensBlocking() {
        val refresh = refreshToken()
        if (refresh.isBlank()) {
            clearSession(cancelWork = true)
            throw BackendException("登录已失效，请重新登录", HttpURLConnection.HTTP_UNAUTHORIZED)
        }
        try {
            val data = requestRaw(
                "POST",
                "/api/v1/auth/refresh",
                JSONObject().put("refreshToken", refresh),
            ) as JSONObject
            saveTokens(data.getJSONObject("tokens"))
        } catch (error: Exception) {
            clearSession(cancelWork = true)
            throw BackendException("登录已失效，请重新登录", HttpURLConnection.HTTP_UNAUTHORIZED)
        }
    }

    private fun requestRaw(
        method: String,
        path: String,
        body: JSONObject? = null,
        accessToken: String? = null,
    ): Any? {
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 12_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            runCatching { telemetry.headers() }.getOrNull()?.forEach { (name, value) ->
                connection.setRequestProperty(name, value)
            }
            if (!accessToken.isNullOrBlank()) connection.setRequestProperty("Authorization", "Bearer $accessToken")
            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            val response = runCatching { JSONObject(raw) }.getOrElse {
                throw BackendException("服务器返回内容无法识别", status)
            }
            if (status !in 200..299 || !response.optBoolean("success")) {
                val message = response.optJSONObject("error")?.optString("message")
                    ?.takeIf { it.isNotBlank() } ?: "请求失败（$status）"
                throw BackendException(message, status)
            }
            return response.opt("data").takeUnless { it == JSONObject.NULL }
        } finally {
            connection.disconnect()
        }
    }

    private fun saveSession(user: JSONObject, tokens: JSONObject) {
        preferences.edit {
            putString(KEY_USER_ID, user.optString("id"))
            putString(KEY_ACCOUNT, user.optString("account"))
            putString(KEY_DISPLAY_NAME, user.optString("display_name", user.optString("displayName")))
        }
        saveTokens(tokens)
        mutableState.value = loadState()
    }

    private fun saveTokens(tokens: JSONObject) {
        tokenStore.putString(KEY_ACCESS_TOKEN, tokens.optString("accessToken"))
        tokenStore.putString(KEY_REFRESH_TOKEN, tokens.optString("refreshToken"))
    }

    private fun clearSession(cancelWork: Boolean) {
        preferences.edit {
            remove(KEY_USER_ID)
            remove(KEY_ACCOUNT)
            remove(KEY_DISPLAY_NAME)
            remove(KEY_DEVICE_ID)
            remove(KEY_LAST_BACKUP_AT)
        }
        tokenStore.remove(KEY_ACCESS_TOKEN, KEY_REFRESH_TOKEN)
        mutableState.value = CloudState()
        if (cancelWork) CloudBackupScheduler.cancel(appContext)
    }

    private fun requireLoggedIn() {
        if (!mutableState.value.isLoggedIn) throw BackendException("请先登录云端账号")
    }

    private fun loadState(): CloudState {
        val id = preferences.getString(KEY_USER_ID, null)
        val account = preferences.getString(KEY_ACCOUNT, null)
        val user = if (!id.isNullOrBlank() && !account.isNullOrBlank() && refreshToken().isNotBlank()) {
            CloudUser(id, account, preferences.getString(KEY_DISPLAY_NAME, "").orEmpty())
        } else {
            null
        }
        return CloudState(user, preferences.getString(KEY_LAST_BACKUP_AT, null))
    }

    private fun accessToken(): String = tokenStore.getString(KEY_ACCESS_TOKEN).orEmpty()

    private fun refreshToken(): String = tokenStore.getString(KEY_REFRESH_TOKEN).orEmpty()

    private fun migrateLegacyTokens() {
        val oldAccess = preferences.getString(KEY_ACCESS_TOKEN, null)
        val oldRefresh = preferences.getString(KEY_REFRESH_TOKEN, null)
        if (!oldAccess.isNullOrBlank() && tokenStore.getString(KEY_ACCESS_TOKEN).isNullOrBlank()) {
            tokenStore.putString(KEY_ACCESS_TOKEN, oldAccess)
        }
        if (!oldRefresh.isNullOrBlank() && tokenStore.getString(KEY_REFRESH_TOKEN).isNullOrBlank()) {
            tokenStore.putString(KEY_REFRESH_TOKEN, oldRefresh)
        }
        preferences.edit(commit = true) {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_REFRESH_TOKEN)
        }
    }

    private fun parseVersion(json: JSONObject) = RemoteVersion(
        versionCode = json.optInt("version_code"),
        versionName = json.optString("version_name"),
        releaseNotes = json.optString("release_notes"),
        downloadUrl = json.optString("download_url"),
        updateAvailable = json.optBoolean("updateAvailable"),
        mustUpdate = json.optBoolean("mustUpdate"),
    )

    private fun parseAds(array: JSONArray?): List<RemoteAd> = buildList {
        if (array == null) return@buildList
        repeat(array.length()) { index ->
            val item = array.getJSONObject(index)
            add(
                RemoteAd(
                    id = item.optLong("id"),
                    placement = item.optString("placement"),
                    slotKey = item.optString("slot_key"),
                    title = item.optString("title"),
                    imageUrl = item.optString("image_url").takeIf { it.isNotBlank() },
                    targetUrl = item.optString("target_url").takeIf { it.isNotBlank() },
                    networkName = item.optString("network_name").takeIf { it.isNotBlank() },
                    adUnitId = item.optString("ad_unit_id").takeIf { it.isNotBlank() },
                    skipSeconds = item.optInt("skip_seconds", 5).coerceIn(0, 30),
                ),
            )
        }
    }

    private fun parseAnnouncements(array: JSONArray?): List<RemoteAnnouncement> = buildList {
        if (array == null) return@buildList
        repeat(array.length()) { index ->
            val item = array.getJSONObject(index)
            add(
                RemoteAnnouncement(
                    id = item.optLong("id"),
                    title = item.optString("title"),
                    content = item.optString("content"),
                    updatedAt = item.optString("updated_at"),
                ),
            )
        }
    }

    companion object {
        private const val PREFS_NAME = "cloud_backend_v1"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_ACCOUNT = "account"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_DEVICE_KEY = "device_key"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_LAST_BACKUP_AT = "last_backup_at"
        private const val BACKUP_SCHEMA_VERSION = 1
        const val MAX_CLOUD_BACKUPS = 7

        fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
