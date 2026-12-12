package com.example.huangli.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppTelemetryTest {
    @Test
    fun `parses Google Play install referrer utm parameters`() {
        val parsed = AppTelemetry.parseReferrer(
            "utm_source=facebook&utm_medium=cpc&utm_campaign=spring%20sale&gclid=abc123",
        )
        assertEquals("facebook", parsed["utm_source"])
        assertEquals("cpc", parsed["utm_medium"])
        assertEquals("spring sale", parsed["utm_campaign"])
        assertEquals("abc123", parsed["gclid"])
    }

    @Test
    fun `organic Play referrer and blank input are handled`() {
        val organic = AppTelemetry.parseReferrer("utm_source=google-play&utm_medium=organic")
        assertEquals("google-play", organic["utm_source"])
        assertEquals("organic", organic["utm_medium"])
        assertTrue(AppTelemetry.parseReferrer(null).isEmpty())
        assertTrue(AppTelemetry.parseReferrer("").isEmpty())
    }
}
