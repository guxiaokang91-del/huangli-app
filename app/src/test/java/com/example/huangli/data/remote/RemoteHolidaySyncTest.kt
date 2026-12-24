package com.example.huangli.data.remote

import com.example.huangli.domain.model.HolidayBadgeKind
import com.example.huangli.domain.model.RegionalHolidayEngine
import com.example.huangli.ui.i18n.ResolvedLanguage
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteHolidaySyncTest {
    private val dayMs = 24L * 60L * 60L * 1000L

    @Test
    fun checkIntervalRespects30DayAndYearChangeCache() {
        val t0 = 1_700_000_000_000L
        // First time ever -> should check
        assertTrue(RemoteHolidaySync.shouldCheckNow(0L, 0, t0, 2026))
        // 5 days later in same year -> do NOT poll
        assertFalse(RemoteHolidaySync.shouldCheckNow(t0, 2026, t0 + 5 * dayMs, 2026))
        // 29 days later in same year -> do NOT poll
        assertFalse(RemoteHolidaySync.shouldCheckNow(t0, 2026, t0 + 29 * dayMs, 2026))
        // 30 days later -> check once
        assertTrue(RemoteHolidaySync.shouldCheckNow(t0, 2026, t0 + 30 * dayMs, 2026))
        // Calendar year changed -> check immediately
        assertTrue(RemoteHolidaySync.shouldCheckNow(t0, 2026, t0 + 2 * dayMs, 2027))
    }

    @Test
    fun remoteScheduleOverridesChinaMainlandHolidayAndMakeupWorkday() {
        val sampleJson = """
            {
              "2028-01-01": {"name": "元旦", "isWork": false},
              "2028-01-02": {"name": "元旦调休", "isWork": true}
            }
        """.trimIndent()
        val parsed = RemoteHolidaySync.parseScheduleJson(sampleJson)
        assertEquals(2, parsed.size)

        try {
            RegionalHolidayEngine.applyRemoteCnSchedule(parsed)
            val rest = RegionalHolidayEngine.resolve(LocalDate.of(2028, 1, 1), ResolvedLanguage.ZH_HANS)
            assertEquals(HolidayBadgeKind.STATUTORY_REST, rest.badgeKind)
            assertEquals("休", rest.badgeText)

            val work = RegionalHolidayEngine.resolve(LocalDate.of(2028, 1, 2), ResolvedLanguage.ZH_HANS)
            assertEquals(HolidayBadgeKind.MAKEUP_WORKDAY, work.badgeKind)
            assertEquals("班", work.badgeText)
        } finally {
            RegionalHolidayEngine.applyRemoteCnSchedule(emptyMap())
        }
    }
}
