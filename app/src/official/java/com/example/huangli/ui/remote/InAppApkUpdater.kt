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

data class UpdateDownloadProgress(
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val isIncrementalPatch: Boolean = false,
    val savedPercent: Int = 0,
    val applyingPatch: Boolean = false,
)

/**
 * Direct in-app APK updater for the 'official' direct-download flavor:
 * 1. First checks /api/v1/public/apk-patch?from=<versionCode> for a tiny HDIFF1 incremental patch.
 * 2. Downloads ONLY the changed patch bytes (~20-35% of full APK), reconstructs the byte-exact
 *    target APK from the installed base APK with SHA-256 verification, and launches the installer.
 * 3. Automatically falls back to direct full APK download if no patch exists or patching fails.
 *
 * Never included in Google Play builds.
 */
object InAppApkUpdater {
    private data class PatchOffer(
        val patchUrl: String,
        val patchSize: Long,
        val savedPercent: Int,
        val fullUrl: String,
    )

    fun canDownloadDirectly(url: String): Boolean {
        if (!BuildConfig.ALLOW_SELF_UPDATE) return false
        val lower = url.trim().lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return false
        // Official flavor can always try incremental patch endpoint first or direct .apk URLs
        val path = lower.substringBefore('?')
        return path.endsWith(".apk") ||
            path.contains("/downloads/") ||
            path.contains("/apk-download") ||
            BuildConfig.BACKEND_URL.isNotBlank()
    }

    suspend fun downloadAndInstall(
        context: Context,
        downloadUrl: String,
        onProgress: (UpdateDownloadProgress) -> Unit,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outApk = File(dir, "huangli-update.apk")
            if (outApk.exists()) outApk.delete()

            // Step 1: Try incremental HDIFF1 patch first (only downloads changed parts!)
            val offer = fetchPatchOffer(BuildConfig.VERSION_CODE)
            if (offer != null && offer.patchUrl.isNotBlank()) {
                val baseApk = File(context.applicationInfo.sourceDir)
                val patchFile = File(dir, "huangli-delta.hdiff")
                val patchApplied = runCatching {
                    streamDownload(offer.patchUrl, patchFile) { dl, tot ->
                        onProgress(
                            UpdateDownloadProgress(
                                downloadedBytes = dl,
                                totalBytes = if (tot > 0L) tot else offer.patchSize,
                                isIncrementalPatch = true,
                                savedPercent = offer.savedPercent,
                                applyingPatch = false,
                            ),
                        )
                    }
                    onProgress(
                        UpdateDownloadProgress(
                            downloadedBytes = patchFile.length(),
                            totalBytes = patchFile.length(),
                            isIncrementalPatch = true,
                            savedPercent = offer.savedPercent,
                            applyingPatch = true,
                        ),
                    )
                    ApkDiffPatcher.applyPatch(baseApk, patchFile, outApk).getOrThrow()
                }.also {
                    patchFile.delete()
                }.isSuccess

                if (patchApplied && outApk.isFile && outApk.length() > 100_000L) {
                    withContext(Dispatchers.Main) { launchInstaller(context, outApk) }
                    return@runCatching
                }
            }

            // Step 2: Fallback to direct full APK download if a direct .apk URL is available
            val directUrl = listOf(offer?.fullUrl.orEmpty(), downloadUrl)
                .firstOrNull { isDirectApkUrl(it) }
                ?: error("No direct APK or patch URL available")

            streamDownload(directUrl, outApk) { dl, tot ->
                onProgress(
                    UpdateDownloadProgress(
                        downloadedBytes = dl,
                        totalBytes = tot,
                        isIncrementalPatch = false,
                        savedPercent = 0,
                        applyingPatch = false,
                    ),
                )
            }
            if (!outApk.isFile || outApk.length() < 100_000L) {
                error("Downloaded APK is invalid")
            }
            withContext(Dispatchers.Main) { launchInstaller(context, outApk) }
        }
    }

    private fun isDirectApkUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) return false
        val path = lower.substringBefore('?')
        return path.endsWith(".apk") || path.contains("/downloads/") || path.contains("/apk-download")
    }

    private fun fetchPatchOffer(fromVersionCode: Int): PatchOffer? = runCatching {
        val base = BuildConfig.BACKEND_URL.trimEnd('/')
        val conn = (URL("$base/api/v1/public/apk-patch?from=$fromVersionCode").openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
            requestMethod = "GET"
        }
        try {
            if (conn.responseCode !in 200..299) return@runCatching null
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val hasPatch = Regex(""""hasPatch"\s*:\s*(true|false)""").find(body)?.groupValues?.get(1) == "true"
            val fullUrl = Regex(""""fullUrl"\s*:\s*"([^"]*)"""").find(body)?.groupValues?.get(1)?.replace("\\/", "/") ?: ""
            if (!hasPatch) {
                return@runCatching if (fullUrl.isNotBlank()) PatchOffer("", 0L, 0, fullUrl) else null
            }
            val patchUrl = Regex(""""patchUrl"\s*:\s*"([^"]*)"""").find(body)?.groupValues?.get(1)?.replace("\\/", "/") ?: ""
            val patchSize = Regex(""""patchSize"\s*:\s*(\d+)""").find(body)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
            val savedPct = Regex(""""savedPercent"\s*:\s*([\d.]+)""").find(body)?.groupValues?.get(1)?.toDoubleOrNull()?.toInt() ?: 0
            PatchOffer(patchUrl, patchSize, savedPct, fullUrl)
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun streamDownload(
        downloadUrl: String,
        outFile: File,
        onBytes: (Long, Long) -> Unit,
    ) {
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
            if (activeConn.responseCode !in 200..299) error("HTTP ${activeConn.responseCode}")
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
                        onBytes(downloaded, totalBytes)
                    }
                }
            }
        } finally {
            activeConn.disconnect()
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
