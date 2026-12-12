package com.example.huangli.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.huangli.domain.model.AppLockState
import com.example.huangli.domain.model.AppLockTimeout
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal interface AppLockStore {
    fun getBoolean(key: String, default: Boolean): Boolean
    fun getInt(key: String, default: Int): Int
    fun getLong(key: String, default: Long): Long
    fun getString(key: String, default: String?): String?
    fun update(commit: Boolean = false, block: AppLockStoreEditor.() -> Unit)
}

internal interface AppLockStoreEditor {
    fun putBoolean(key: String, value: Boolean)
    fun putInt(key: String, value: Int)
    fun putLong(key: String, value: Long)
    fun putString(key: String, value: String)
    fun remove(key: String)
}

private class SharedPrefsAppLockStore(context: Context) : AppLockStore {
    private val prefs = context.applicationContext.getSharedPreferences("app_security_lock_v1", Context.MODE_PRIVATE)

    override fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
    override fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)
    override fun getLong(key: String, default: Long): Long = prefs.getLong(key, default)
    override fun getString(key: String, default: String?): String? = prefs.getString(key, default)

    override fun update(commit: Boolean, block: AppLockStoreEditor.() -> Unit) {
        prefs.edit(commit = commit) {
            val adapter = object : AppLockStoreEditor {
                override fun putBoolean(key: String, value: Boolean) {
                    this@edit.putBoolean(key, value)
                }

                override fun putInt(key: String, value: Int) {
                    this@edit.putInt(key, value)
                }

                override fun putLong(key: String, value: Long) {
                    this@edit.putLong(key, value)
                }

                override fun putString(key: String, value: String) {
                    this@edit.putString(key, value)
                }

                override fun remove(key: String) {
                    this@edit.remove(key)
                }
            }
            adapter.block()
        }
    }
}

class AppLockRepository internal constructor(
    private val store: AppLockStore,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    constructor(
        context: Context,
        clock: () -> Long = System::currentTimeMillis,
    ) : this(SharedPrefsAppLockStore(context), clock)

    private var lastBackgroundAtMillis: Long? = null

    private val mutableState = MutableStateFlow(loadInitialState())
    val state: StateFlow<AppLockState> = mutableState

    fun isPinConfigured(): Boolean = mutableState.value.isEnabled

    fun setPin(newPin: String, hint: String = ""): Boolean {
        val clean = newPin.trim()
        if (clean.length !in 4..6 || !clean.all(Char::isDigit)) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = deriveHash(clean, salt)
        val cleanHint = hint.trim().take(24)
        val encoder = Base64.getEncoder().withoutPadding()
        store.update(commit = true) {
            putBoolean(KEY_ENABLED, true)
            putInt(KEY_PIN_LEN, clean.length)
            putString(KEY_SALT, encoder.encodeToString(salt))
            putString(KEY_HASH, encoder.encodeToString(hash))
            putString(KEY_HINT, cleanHint)
            putInt(KEY_FAILED, 0)
            putLong(KEY_COOLDOWN_UNTIL, 0L)
        }
        mutableState.value = mutableState.value.copy(
            isEnabled = true,
            isLocked = false,
            pinLength = clean.length,
            hint = cleanHint,
            failedAttempts = 0,
            cooldownUntilMillis = 0L,
        )
        return true
    }

    fun setTimeout(timeout: AppLockTimeout) {
        store.update { putString(KEY_TIMEOUT, timeout.name) }
        mutableState.value = mutableState.value.copy(timeout = timeout)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        store.update { putBoolean(KEY_BIOMETRIC, enabled) }
        mutableState.value = mutableState.value.copy(biometricEnabled = enabled)
    }

    fun unlockWithBiometric(): Boolean {
        val current = mutableState.value
        if (!current.isEnabled || !current.biometricEnabled) return false
        store.update {
            putInt(KEY_FAILED, 0)
            putLong(KEY_COOLDOWN_UNTIL, 0L)
        }
        mutableState.value = current.copy(
            isLocked = false,
            failedAttempts = 0,
            cooldownUntilMillis = 0L,
        )
        return true
    }

    fun verifyAndUnlock(pin: String): Boolean {
        val now = clock()
        val current = mutableState.value
        if (!current.isEnabled) {
            mutableState.value = current.copy(isLocked = false)
            return true
        }
        if (current.cooldownUntilMillis > now) return false
        if (verifyPinInternal(pin)) {
            store.update {
                putInt(KEY_FAILED, 0)
                putLong(KEY_COOLDOWN_UNTIL, 0L)
            }
            mutableState.value = current.copy(
                isLocked = false,
                failedAttempts = 0,
                cooldownUntilMillis = 0L,
            )
            return true
        }
        val attempts = current.failedAttempts + 1
        val cooldown = if (attempts >= MAX_ATTEMPTS_BEFORE_COOLDOWN) now + COOLDOWN_MILLIS else 0L
        val nextAttempts = if (cooldown > 0L) 0 else attempts
        store.update {
            putInt(KEY_FAILED, nextAttempts)
            putLong(KEY_COOLDOWN_UNTIL, cooldown)
        }
        mutableState.value = current.copy(
            failedAttempts = attempts,
            cooldownUntilMillis = cooldown,
        )
        return false
    }

    fun verifyCurrentPin(pin: String): Boolean {
        if (!mutableState.value.isEnabled) return true
        val now = clock()
        if (mutableState.value.cooldownUntilMillis > now) return false
        return verifyPinInternal(pin)
    }

    fun disableLock() {
        store.update(commit = true) {
            putBoolean(KEY_ENABLED, false)
            putBoolean(KEY_BIOMETRIC, false)
            remove(KEY_SALT)
            remove(KEY_HASH)
            remove(KEY_HINT)
            putInt(KEY_FAILED, 0)
            putLong(KEY_COOLDOWN_UNTIL, 0L)
        }
        lastBackgroundAtMillis = null
        mutableState.value = AppLockState(
            isEnabled = false,
            isLocked = false,
            timeout = mutableState.value.timeout,
            biometricEnabled = false,
        )
    }

    fun lockNow() {
        if (mutableState.value.isEnabled) {
            mutableState.value = mutableState.value.copy(isLocked = true)
        }
    }

    fun onAppBackgrounded() {
        if (mutableState.value.isEnabled) {
            lastBackgroundAtMillis = clock()
        }
    }

    fun onAppForegrounded() {
        val current = mutableState.value
        if (!current.isEnabled || current.isLocked) return
        val bgAt = lastBackgroundAtMillis ?: return
        val elapsed = (clock() - bgAt).coerceAtLeast(0L)
        if (elapsed >= current.timeout.timeoutMillis) {
            mutableState.value = current.copy(isLocked = true)
        }
        lastBackgroundAtMillis = null
    }

    private fun verifyPinInternal(pin: String): Boolean {
        val saltB64 = store.getString(KEY_SALT, null) ?: return false
        val hashB64 = store.getString(KEY_HASH, null) ?: return false
        return runCatching {
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(saltB64)
            val expected = decoder.decode(hashB64)
            val actual = deriveHash(pin.trim(), salt)
            MessageDigest.isEqual(expected, actual)
        }.getOrDefault(false)
    }

    private fun loadInitialState(): AppLockState {
        val enabled = store.getBoolean(KEY_ENABLED, false) &&
            !store.getString(KEY_HASH, null).isNullOrBlank()
        val timeout = runCatching {
            enumValueOf<AppLockTimeout>(store.getString(KEY_TIMEOUT, AppLockTimeout.IMMEDIATE.name)!!)
        }.getOrDefault(AppLockTimeout.IMMEDIATE)
        val pinLen = store.getInt(KEY_PIN_LEN, 4).coerceIn(4, 6)
        val hint = store.getString(KEY_HINT, "").orEmpty()
        val failed = store.getInt(KEY_FAILED, 0)
        val cooldown = store.getLong(KEY_COOLDOWN_UNTIL, 0L)
        val biometric = enabled && store.getBoolean(KEY_BIOMETRIC, false)
        return AppLockState(
            isEnabled = enabled,
            isLocked = enabled,
            pinLength = pinLen,
            hint = hint,
            timeout = timeout,
            biometricEnabled = biometric,
            failedAttempts = failed,
            cooldownUntilMillis = cooldown,
        )
    }

    companion object {
        internal fun deriveHash(pin: String, salt: ByteArray): ByteArray {
            val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        }

        private const val KEY_ENABLED = "lock_enabled"
        private const val KEY_PIN_LEN = "pin_length"
        private const val KEY_SALT = "pin_salt"
        private const val KEY_HASH = "pin_hash"
        private const val KEY_HINT = "pin_hint"
        private const val KEY_TIMEOUT = "lock_timeout"
        private const val KEY_BIOMETRIC = "biometric_enabled"
        private const val KEY_FAILED = "failed_attempts"
        private const val KEY_COOLDOWN_UNTIL = "cooldown_until"
        private const val PBKDF2_ITERATIONS = 12_000
        private const val MAX_ATTEMPTS_BEFORE_COOLDOWN = 5
        private const val COOLDOWN_MILLIS = 30_000L
    }
}
