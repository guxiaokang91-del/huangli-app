package com.example.huangli.data.local

import com.example.huangli.domain.model.AppLockTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockRepositoryTest {

    private class FakeAppLockStore : AppLockStore {
        private val map = mutableMapOf<String, Any>()

        override fun getBoolean(key: String, default: Boolean): Boolean = map[key] as? Boolean ?: default
        override fun getInt(key: String, default: Int): Int = map[key] as? Int ?: default
        override fun getLong(key: String, default: Long): Long = map[key] as? Long ?: default
        override fun getString(key: String, default: String?): String? = map[key] as? String ?: default

        override fun update(commit: Boolean, block: AppLockStoreEditor.() -> Unit) {
            val editor = object : AppLockStoreEditor {
                override fun putBoolean(key: String, value: Boolean) {
                    map[key] = value
                }

                override fun putInt(key: String, value: Int) {
                    map[key] = value
                }

                override fun putLong(key: String, value: Long) {
                    map[key] = value
                }

                override fun putString(key: String, value: String) {
                    map[key] = value
                }

                override fun remove(key: String) {
                    map.remove(key)
                }
            }
            editor.block()
        }
    }

    @Test
    fun `setPin hashes PIN and cold restart boots in locked state`() {
        val store = FakeAppLockStore()
        var now = 1_000_000L
        val repo = AppLockRepository(store) { now }

        assertFalse(repo.isPinConfigured())
        assertFalse(repo.setPin("12a4"))
        assertFalse(repo.setPin("123"))

        assertTrue(repo.setPin("2580", "生日后四位"))
        assertTrue(repo.state.value.isEnabled)
        assertFalse(repo.state.value.isLocked)
        assertEquals("生日后四位", repo.state.value.hint)

        // Cold restart from same persisted store starts locked
        val restarted = AppLockRepository(store) { now }
        assertTrue(restarted.state.value.isEnabled)
        assertTrue(restarted.state.value.isLocked)
        assertFalse(restarted.verifyAndUnlock("0000"))
        assertTrue(restarted.state.value.isLocked)
        assertTrue(restarted.verifyAndUnlock("2580"))
        assertFalse(restarted.state.value.isLocked)
    }

    @Test
    fun `five wrong attempts trigger 30s cooldown and block until elapsed`() {
        val store = FakeAppLockStore()
        var now = 5_000_000L
        val repo = AppLockRepository(store) { now }
        assertTrue(repo.setPin("1357"))
        repo.lockNow()
        assertTrue(repo.state.value.isLocked)

        repeat(4) {
            assertFalse(repo.verifyAndUnlock("9999"))
            assertEquals(0L, repo.state.value.cooldownUntilMillis)
        }
        // 5th wrong attempt triggers 30_000ms cooldown
        assertFalse(repo.verifyAndUnlock("9999"))
        assertEquals(now + 30_000L, repo.state.value.cooldownUntilMillis)

        // Even correct PIN is rejected while cooldown is active
        now += 15_000L
        assertFalse(repo.verifyAndUnlock("1357"))
        assertTrue(repo.state.value.isLocked)

        // Once cooldown expires, correct PIN unlocks cleanly
        now += 16_000L
        assertTrue(repo.verifyAndUnlock("1357"))
        assertFalse(repo.state.value.isLocked)
        assertEquals(0, repo.state.value.failedAttempts)
        assertEquals(0L, repo.state.value.cooldownUntilMillis)
    }

    @Test
    fun `background and foreground respect configured AppLockTimeout`() {
        val store = FakeAppLockStore()
        var now = 10_000L
        val repo = AppLockRepository(store) { now }
        repo.setPin("8888")
        repo.setTimeout(AppLockTimeout.ONE_MINUTE)

        repo.onAppBackgrounded()
        now += 45_000L
        repo.onAppForegrounded()
        assertFalse("Should remain unlocked under 60s", repo.state.value.isLocked)

        repo.onAppBackgrounded()
        now += 61_000L
        repo.onAppForegrounded()
        assertTrue("Should lock after 60s in background", repo.state.value.isLocked)

        repo.disableLock()
        assertFalse(repo.state.value.isEnabled)
        assertFalse(repo.state.value.isLocked)
    }

    @Test
    fun `biometric lock persists unlocks cleanly and resets when PIN lock is disabled`() {
        val store = FakeAppLockStore()
        var now = 20_000L
        val repo = AppLockRepository(store) { now }
        assertTrue(repo.setPin("2468"))
        assertFalse(repo.state.value.biometricEnabled)
        assertFalse("Cannot biometric-unlock while biometricEnabled is false", repo.unlockWithBiometric())

        repo.setBiometricEnabled(true)
        assertTrue(repo.state.value.biometricEnabled)

        // Restart boots locked with biometricEnabled preserved
        val restarted = AppLockRepository(store) { now }
        assertTrue(restarted.state.value.isLocked)
        assertTrue(restarted.state.value.biometricEnabled)
        assertTrue(restarted.unlockWithBiometric())
        assertFalse(restarted.state.value.isLocked)

        // Disabling lock clears biometricEnabled too
        restarted.disableLock()
        assertFalse(restarted.state.value.biometricEnabled)
    }
}
