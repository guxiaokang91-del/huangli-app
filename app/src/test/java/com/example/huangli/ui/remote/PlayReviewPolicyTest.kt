package com.example.huangli.ui.remote

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlayReviewPolicyTest {
    private val dayMs = 24L * 60L * 60L * 1000L

    @Test
    fun neverPromptsOnOfficialChannel() {
        val rng = Random(42)
        val t0 = 1_700_000_000_000L
        var state = PlayReviewState()
        repeat(6) {
            state = PlayReviewPolicy.recordLaunch(state, t0 + 5 * dayMs, rng)
        }
        assertFalse(PlayReviewPolicy.shouldPrompt(state, t0 + 5 * dayMs, isPlayChannel = false))
    }

    @Test
    fun triggersAfterRandomizedLaunchAndTimeThreshold() {
        val rng = Random(7)
        val t0 = 1_700_000_000_000L
        var state = PlayReviewPolicy.recordLaunch(PlayReviewState(), t0, rng)
        // First launch should never prompt
        assertFalse(PlayReviewPolicy.shouldPrompt(state, t0, isPlayChannel = true))
        // Even 5 launches on day 0 should wait for earliest time threshold
        repeat(5) {
            state = PlayReviewPolicy.recordLaunch(state, t0 + 3600_000L, rng)
        }
        assertFalse(PlayReviewPolicy.shouldPrompt(state, t0 + 3600_000L, isPlayChannel = true))
        // After 3 days, should prompt
        assertTrue(PlayReviewPolicy.shouldPrompt(state, t0 + 3 * dayMs, isPlayChannel = true))
    }

    @Test
    fun deferAndOptOutRespectCooldownAndCap() {
        val rng = Random(123)
        val t0 = 1_700_000_000_000L
        var state = PlayReviewPolicy.recordLaunch(PlayReviewState(), t0, rng)
        repeat(5) { state = PlayReviewPolicy.recordLaunch(state, t0 + 3 * dayMs, rng) }
        assertTrue(PlayReviewPolicy.shouldPrompt(state, t0 + 3 * dayMs, isPlayChannel = true))

        // Deferring sets a 10..21 day and 5..9 launch cooldown
        state = PlayReviewPolicy.onDeferred(state, t0 + 3 * dayMs, rng)
        assertFalse(PlayReviewPolicy.shouldPrompt(state, t0 + 5 * dayMs, isPlayChannel = true))

        // Rating or opting out permanently stops prompting
        state = PlayReviewPolicy.onRatedOrOptOut(state)
        assertFalse(PlayReviewPolicy.shouldPrompt(state, t0 + 100 * dayMs, isPlayChannel = true))
    }
}
