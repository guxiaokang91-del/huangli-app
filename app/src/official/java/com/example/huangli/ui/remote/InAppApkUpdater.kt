package com.example.huangli.ui.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.huangli.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Direct in-app APK downloader and installer for the 'official' direct-download flavor.
 * Never included in Google Play builds.
 */
object InAppApkUpdater {
    fun canDownloadDirectly(url: String): Boolean {
        if (!BuildConfig.ALLOW_SELF_UPDATE) return false
        val lower = url.trim().lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return false
        val path = lower.substringBefore('?')
        return path.endsWith(".apk") || path.contains("/downloads/") || path.contains("/apk-download")
    }

    suspend fun downloadAndInstall(
        context: Context,
        downloadUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(dir, "huangli-update.apk")
            if (outFile.exists()) outFile.delete()

            var currentUrl = downloadUrl.trim()
            var conn: HttpURLConnection? = null
            var redirects = 0
            while (redirects < 5) {
                val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    instanceFollowRedirects = true
                }
                val code = c.responseCode
                if (code in 300..399) {
                    val loc = c.getHeaderField("Location")
                    c.disconnect()
                    if (loc.isNullOrBlank()) error("Redirect without location")
                    currentUrl = loc
                    redirects++
                    continue
                }
                conn = c
                break
            }
            val activeConn = conn ?: error("Too many redirects")
            try {
                if (activeConn.responseCode !in 200..299) {
                    error("HTTP ${activeConn.responseCode}")
                }
                val totalBytes = activeConn.contentLengthLong
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)
                activeConn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            onProgress(downloaded, totalBytes)
                        }
                    }
                }
            } finally {
                activeConn.disconnect()
            }

            if (!outFile.exists() || outFile.length() < 100_000L) {
                error("Downloaded file is invalid")
            }

            withContext(Dispatchers.Main) {
                launchInstaller(context, outFile)
            }
        }
    }

    private fun launchInstaller(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(settingsIntent) }
            return
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }
}
