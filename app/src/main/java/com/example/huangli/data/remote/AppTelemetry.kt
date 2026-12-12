package com.example.huangli.data.remote

import android.content.Context
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.edit
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import com.example.huangli.BuildConfig
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 匿名渠道统计信息：用于后台区分 Google Play / 官网 APK 渠道、安装来源、推广活动与国家地区。
 *
 * - installId 是本应用自己生成的随机 UUID（卸载重装即变化），不读取任何系统硬件标识；
 * - 推广活动来自 Google Play Install Referrer（utm_source / utm_medium / utm_campaign）。
 */
class AppTelemetry(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val installId: String by lazy {
        prefs.getString(KEY_INSTALL_ID, null)?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString().also { id -> prefs.edit { putString(KEY_INSTALL_ID, id) } }
    }

    /** 构建渠道：play = Google Play 包，official = 官网直装包。 */
    val channel: String = BuildConfig.FLAVOR.ifBlank { "official" }

    val installerPackage: String by lazy { resolveInstaller().orEmpty() }

    /** 返回所有请求都携带的匿名渠道头。 */
    fun headers(): Map<String, String> = buildMap {
        put("X-App-Channel", channel)
        put("X-App-Package", appContext.packageName)
        put("X-App-Version-Code", BuildConfig.VERSION_CODE.toString())
        put("X-App-Version-Name", BuildConfig.VERSION_NAME)
        put("X-Install-Id", installId)
        put("X-Installer", installerPackage.ifBlank { "unknown" })
        put("X-Device-Country", deviceCountry())
        put("X-Device-Lang", Locale.getDefault().toLanguageTag().take(24))
        put("X-Os-Sdk", Build.VERSION.SDK_INT.toString())
        put("X-Device-Model", "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(96).asciiHeader())
        cachedReferrer()?.let { put("X-Install-Referrer", URLEncoder.encode(it, StandardCharsets.UTF_8.name()).take(900)) }
    }

    /** 首次启动时读取 Google Play 安装来源（最多等待 [timeoutMs]），之后直接用缓存。 */
    suspend fun ensureInstallReferrer(timeoutMs: Long = 2_500L) {
        if (prefs.getBoolean(KEY_REFERRER_DONE, false)) return
        if (installerPackage != PLAY_STORE_PACKAGE) {
            prefs.edit { putBoolean(KEY_REFERRER_DONE, true) }
            return
        }
        val referrer = withTimeoutOrNull(timeoutMs) { queryInstallReferrer() } ?: return
        prefs.edit {
            putString(KEY_REFERRER, referrer.orEmpty())
            putBoolean(KEY_REFERRER_DONE, true)
        }
    }

    /** 当天还没上报过启动（例如 App 长期挂后台跨天继续使用）时返回 true。 */
    fun needsDailyPing(today: LocalDate = LocalDate.now()): Boolean =
        prefs.getString(KEY_LAST_PING_DAY, null) != today.toString()

    fun markPinged(today: LocalDate = LocalDate.now()) {
        prefs.edit { putString(KEY_LAST_PING_DAY, today.toString()) }
    }

    /** 累加当日待上报的前台使用时长（秒），离线时自动缓存在本地，下次联网补报。 */
    fun addPendingUsageSeconds(seconds: Long, day: LocalDate = LocalDate.now()) {
        if (seconds <= 0L) return
        val dayKey = day.toString()
        val existingDay = prefs.getString(KEY_USAGE_DAY, null)
        val existingSec = if (existingDay == dayKey) prefs.getLong(KEY_USAGE_PENDING_SEC, 0L) else 0L
        prefs.edit {
            putString(KEY_USAGE_DAY, dayKey)
            putLong(KEY_USAGE_PENDING_SEC, (existingSec + seconds).coerceAtMost(86_400L))
        }
    }

    fun peekPendingUsage(): Pair<String, Long>? {
        val sec = prefs.getLong(KEY_USAGE_PENDING_SEC, 0L)
        if (sec <= 0L) return null
        val day = prefs.getString(KEY_USAGE_DAY, null) ?: LocalDate.now().toString()
        return day to sec
    }

    fun clearPendingUsage(flushedSeconds: Long) {
        val current = prefs.getLong(KEY_USAGE_PENDING_SEC, 0L)
        prefs.edit { putLong(KEY_USAGE_PENDING_SEC, (current - flushedSeconds).coerceAtLeast(0L)) }
    }

    private fun cachedReferrer(): String? = prefs.getString(KEY_REFERRER, null)?.takeIf { it.isNotBlank() }

    private suspend fun queryInstallReferrer(): String? = suspendCancellableCoroutine { cont ->
        val client = runCatching { InstallReferrerClient.newBuilder(appContext).build() }.getOrNull()
        if (client == null) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        cont.invokeOnCancellation { runCatching { client.endConnection() } }
        runCatching {
            client.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(responseCode: Int) {
                    val value = if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                        runCatching { client.installReferrer.installReferrer }.getOrNull()
                    } else {
                        // FEATURE_NOT_SUPPORTED / DEVELOPER_ERROR：记为空，避免每次启动重复查询
                        ""
                    }
                    runCatching { client.endConnection() }
                    if (cont.isActive) cont.resume(value)
                }

                override fun onInstallReferrerServiceDisconnected() {
                    if (cont.isActive) cont.resume(null)
                }
            })
        }.onFailure { if (cont.isActive) cont.resume(null) }
    }

    @Suppress("DEPRECATION")
    private fun resolveInstaller(): String? = runCatching {
        val pm = appContext.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val info = pm.getInstallSourceInfo(appContext.packageName)
            info.installingPackageName ?: info.initiatingPackageName
        } else {
            pm.getInstallerPackageName(appContext.packageName)
        }
    }.getOrNull()

    private fun deviceCountry(): String {
        val tm = appContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val fromSim = runCatching { tm?.simCountryIso }.getOrNull()
        val fromNetwork = runCatching { tm?.networkCountryIso }.getOrNull()
        val code = listOf(fromSim, fromNetwork, Locale.getDefault().country)
            .firstOrNull { !it.isNullOrBlank() && it.length == 2 }
        return code?.uppercase(Locale.ROOT) ?: "ZZ"
    }

    companion object {
        const val PLAY_STORE_PACKAGE = "com.android.vending"
        private const val PREFS_NAME = "app_telemetry_v1"
        private const val KEY_INSTALL_ID = "install_id"
        private const val KEY_REFERRER = "install_referrer"
        private const val KEY_REFERRER_DONE = "install_referrer_done"
        private const val KEY_LAST_PING_DAY = "last_ping_day"
        private const val KEY_USAGE_DAY = "usage_pending_day"
        private const val KEY_USAGE_PENDING_SEC = "usage_pending_sec"

        /** 解析 utm 参数，便于单测与本地调试。 */
        fun parseReferrer(raw: String?): Map<String, String> {
            if (raw.isNullOrBlank()) return emptyMap()
            return raw.split('&').mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) return@mapNotNull null
                val key = pair.substring(0, idx).trim()
                val value = runCatching { URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name()) }
                    .getOrDefault(pair.substring(idx + 1))
                key to value
            }.toMap()
        }

        private fun String.asciiHeader(): String = filter { it.code in 0x20..0x7E }
    }
}
