package com.example.huangli.ui.remote

import android.app.Activity
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Google Play official Flexible In-App Updates (differential patch download inside the app).
 * Only compiled into the 'play' flavor.
 */
class PlayInAppUpdateController(activity: Activity) {
    private val manager: AppUpdateManager = AppUpdateManagerFactory.create(activity.applicationContext)
    private val _isDownloaded = MutableStateFlow(false)
    val isDownloaded: StateFlow<Boolean> = _isDownloaded.asStateFlow()

    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            _isDownloaded.value = true
        }
    }

    init {
        runCatching { manager.registerListener(listener) }
    }

    fun checkAndStartFlexibleUpdate(activity: Activity) {
        runCatching {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    _isDownloaded.value = true
                    return@addOnSuccessListener
                }
                if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                ) {
                    runCatching {
                        manager.startUpdateFlow(
                            info,
                            activity,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                        )
                    }
                }
            }
        }
    }

    fun onResume() {
        runCatching {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    _isDownloaded.value = true
                }
            }
        }
    }

    fun completeUpdate() {
        runCatching { manager.completeUpdate() }
    }

    fun release() {
        runCatching { manager.unregisterListener(listener) }
    }
}
