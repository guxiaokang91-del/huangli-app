package com.example.huangli.data.remote

import android.content.Context
import androidx.core.content.edit
import com.example.huangli.BuildConfig
import com.example.huangli.domain.model.RegionalHolidayEngine
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Annual/long-TTL cached remote holiday & makeup-workday schedule sync.
 * - Loads cached JSON synchronously on app startup for instant offline rendering.
 * - Checks server at most once every 30 days (or when the calendar year rolls over)
 *   so it never polls unnecessarily.
 */
object RemoteHolidaySync {
    private const val PREFS_NAME = "remote_holiday_cache"
    private const val KEY_VERSION = "version"
    private const val KEY_JSON = "cn_schedule_json"
    private const val KEY_LAST_CHECK_MS = "last_check_ms"
    private const val KEY_LAST_CHECK_YEAR = "last_check_year"
    private const val CHECK_INTERVAL_MS = 30L * 24L * 60L * 60L * 1000L

    fun loadCachedImmediately(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_JSON, null) ?: return
            val parsed = parseScheduleJson(raw)
            if (parsed.isNotEmpty()) {
                RegionalHolidayEngine.applyRemoteCnSchedule(parsed)
            }
        }
    }

    fun shouldCheckNow(
        lastCheckMs: Long,
        lastCheckYear: Int,
        nowMs: Long,
        currentYear: Int,
    ): Boolean {
        if (lastCheckMs <= 0L) return true
        if (currentYear != lastCheckYear) return true
        return (nowMs - lastCheckMs) >= CHECK_INTERVAL_MS
    }

    suspend fun syncIfNeeded(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val nowMs = System.currentTimeMillis()
        val currentYear = LocalDate.now().year
        val lastCheckMs = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        val lastCheckYear = prefs.getInt(KEY_LAST_CHECK_YEAR, 0)
        if (!shouldCheckNow(lastCheckMs, lastCheckYear, nowMs, currentYear)) return

        val cachedVersion = prefs.getInt(KEY_VERSION, 0)
        withContext(Dispatchers.IO) {
            runCatching {
                val base = BuildConfig.BACKEND_URL.trimEnd('/')
                val url = URL("$base/api/v1/public/holidays?v=$cachedVersion")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5_000
                    readTimeout = 5_000
                    requestMethod = "GET"
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val json = JSONObject(body)
                    if (!json.optBoolean("ok", false)) return@runCatching

                    val serverVersion = json.optInt("version", cachedVersion)
                    if (json.optBoolean("upToDate", false)) {
                        prefs.edit {
                            putLong(KEY_LAST_CHECK_MS, nowMs)
                            putInt(KEY_LAST_CHECK_YEAR, currentYear)
                        }
                        return@runCatching
                    }

                    val scheduleObj = json.optJSONObject("cnSchedule") ?: return@runCatching
                    val scheduleStr = scheduleObj.toString()
                    val parsed = parseScheduleJson(scheduleStr)
                    if (parsed.isNotEmpty()) {
                        RegionalHolidayEngine.applyRemoteCnSchedule(parsed)
                        prefs.edit {
                            putInt(KEY_VERSION, serverVersion)
                            putString(KEY_JSON, scheduleStr)
                            putLong(KEY_LAST_CHECK_MS, nowMs)
                            putInt(KEY_LAST_CHECK_YEAR, currentYear)
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }
        }
    }

    private val ENTRY_REGEX = Regex(
        """"(\d{4}-\d{2}-\d{2})"\s*:\s*\{[^{}]*?"name"\s*:\s*"([^"]+)"[^{}]*?"isWork"\s*:\s*(true|false)[^{}]*?\}""",
    )

    internal fun parseScheduleJson(rawJson: String): Map<LocalDate, Pair<String, Boolean>> {
        val result = LinkedHashMap<LocalDate, Pair<String, Boolean>>()
        for (m in ENTRY_REGEX.findAll(rawJson)) {
            val date = runCatching { LocalDate.parse(m.groupValues[1]) }.getOrNull() ?: continue
            val name = m.groupValues[2].trim()
            if (name.isEmpty()) continue
            val isWork = m.groupValues[3] == "true"
            result[date] = name to isWork
        }
        return result
    }
}
