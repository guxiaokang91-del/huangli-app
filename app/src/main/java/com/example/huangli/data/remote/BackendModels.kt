package com.example.huangli.data.remote

data class CloudUser(
    val id: String,
    val account: String,
    val displayName: String,
)

data class CloudState(
    val user: CloudUser? = null,
    val lastBackupAt: String? = null,
) {
    val isLoggedIn: Boolean get() = user != null
}

data class CloudBackup(
    val id: String,
    val source: String,
    val deviceName: String,
    val byteSize: Long,
    val sha256: String,
    val createdAt: String,
)

data class CloudDevice(
    val id: String,
    val name: String,
    val platform: String,
    val appVersion: String,
    val lastActiveAt: String,
    val isCurrent: Boolean,
)

data class RemoteVersion(
    val versionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val updateAvailable: Boolean,
    val mustUpdate: Boolean,
)

data class RemoteAd(
    val id: Long,
    val placement: String,
    val slotKey: String,
    val title: String,
    val imageUrl: String?,
    val targetUrl: String?,
    val networkName: String?,
    val adUnitId: String?,
    val skipSeconds: Int,
)

data class RemoteAnnouncement(
    val id: Long,
    val title: String,
    val content: String,
    val updatedAt: String,
)

data class RemoteContentState(
    val loading: Boolean = false,
    val version: RemoteVersion? = null,
    val splashAds: List<RemoteAd> = emptyList(),
    val fixedAds: List<RemoteAd> = emptyList(),
    val allianceAds: List<RemoteAd> = emptyList(),
    val announcements: List<RemoteAnnouncement> = emptyList(),
    val error: String? = null,
)

class BackendException(
    message: String,
    val statusCode: Int = 0,
) : Exception(message)
