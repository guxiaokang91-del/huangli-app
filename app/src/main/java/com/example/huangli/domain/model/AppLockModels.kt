package com.example.huangli.domain.model

enum class AppLockTimeout(val displayName: String, val timeoutMillis: Long) {
    IMMEDIATE("即刻", 0L),
    ONE_MINUTE("1分", 60_000L),
    FIVE_MINUTES("5分", 300_000L),
}

enum class BiometricHardwareStatus {
    /** Device has biometric hardware and at least one fingerprint/face enrolled. */
    READY,

    /** Device has biometric hardware, but user has not enrolled fingerprint/face in system settings yet. */
    NOT_ENROLLED,

    /** Low-end / unsupported device with no biometric hardware available — hide biometric UI completely. */
    UNSUPPORTED,
}

data class AppLockState(
    val isEnabled: Boolean = false,
    val isLocked: Boolean = false,
    val pinLength: Int = 4,
    val hint: String = "",
    val timeout: AppLockTimeout = AppLockTimeout.IMMEDIATE,
    val biometricEnabled: Boolean = false,
    val failedAttempts: Int = 0,
    val cooldownUntilMillis: Long = 0L,
)
