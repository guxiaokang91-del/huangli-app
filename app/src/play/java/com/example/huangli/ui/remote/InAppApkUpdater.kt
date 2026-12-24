package com.example.huangli.ui.remote

import android.content.Context

data class UpdateDownloadProgress(
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val isIncrementalPatch: Boolean = false,
    val savedPercent: Int = 0,
    val applyingPatch: Boolean = false,
)

/**
 * No-op stub for the Google Play flavor (Play builds update strictly via Google Play In-App Updates).
 */
object InAppApkUpdater {
    fun canDownloadDirectly(@Suppress("UNUSED_PARAMETER") url: String): Boolean = false

    suspend fun downloadAndInstall(
        @Suppress("UNUSED_PARAMETER") context: Context,
        @Suppress("UNUSED_PARAMETER") downloadUrl: String,
        @Suppress("UNUSED_PARAMETER") onProgress: (UpdateDownloadProgress) -> Unit,
    ): Result<Unit> = Result.failure(UnsupportedOperationException("Not available on Google Play flavor"))
}
