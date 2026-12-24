package com.example.huangli.ui.remote

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * No-op stub for the 'official' flavor (Play Core is not bundled in official builds).
 */
class PlayInAppUpdateController(@Suppress("UNUSED_PARAMETER") activity: Activity) {
    private val _isDownloaded = MutableStateFlow(false)
    val isDownloaded: StateFlow<Boolean> = _isDownloaded.asStateFlow()

    fun checkAndStartFlexibleUpdate(@Suppress("UNUSED_PARAMETER") activity: Activity) = Unit
    fun onResume() = Unit
    fun completeUpdate() = Unit
    fun release() = Unit
}
