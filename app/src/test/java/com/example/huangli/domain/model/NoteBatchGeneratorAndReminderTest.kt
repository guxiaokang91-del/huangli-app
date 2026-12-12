package com.example.huangli.domain.model

import com.example.huangli.reminder.ReminderScheduler
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteBatchGeneratorAndReminderTest {

    @Test
    fun `monthly fixed day starts in current month if upcoming or next month if already passed`() {
        val dec4 = LocalDate.of(2026, 12, 4)
        val datesFromDec4 = NoteBatchGenerator.generateDates(
            anchorDate = dec4,
            mode = NoteRepeatMode.MONTHLY,
            count = 4,
            monthlyDayOfMonth = 15,
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2027, 1, 15),
                LocalDate.of(2027, 2, 15),
                LocalDate.of(2027, 3, 15),
            ),
            datesFromDec4,
        )

        // When anchor is Dec 20 and fixed day is 15th, Dec 15 already passed -> starts Jan 15
        val dec20 = LocalDate.of(2026, 12, 20)
        val datesFromDec20 = NoteBatchGenerator.generateDates(
            anchorDate = dec20,
            mode = NoteRepeatMode.MONTHLY,
            count = 3,
            monthlyDayOfMonth = 15,
        )
        assertEquals(
            listOf(
                LocalDate.of(2027, 1, 15),
                LocalDate.of(2027, 2, 15),
                LocalDate.of(2027, 3, 15),
            ),
            datesFromDec20,
        )
    }

    @Test
    fun `monthly 31st clamps cleanly across 28-day 29-day and 30-day months without drifting`() {
        val jan10Leap = LocalDate.of(2028, 1, 10)
        val dates = NoteBatchGenerator.generateDates(
            anchorDate = jan10Leap,
            mode = NoteRepeatMode.MONTHLY,
            count = 4,
            monthlyDayOfMonth = 31,
        )
        assertEquals(
            listOf(
                LocalDate.of(2028, 1, 31),
                LocalDate.of(2028, 2, 29),
                LocalDate.of(2028, 3, 31),
                LocalDate.of(2028, 4, 30),
            ),
            dates,
        )
        assertEquals("每月31日", NoteBatchGenerator.buildRuleLabel(NoteRepeatMode.MONTHLY, jan10Leap, 31))
    }

    @Test
    fun `nextDailyTriggerMillis schedules today when in future and tomorrow when passed`() {
        val zone = ZoneId.of("Asia/Shanghai")
        val nowAt1120 = ZonedDateTime.of(2026, 12, 4, 11, 20, 30, 0, zone).toInstant().toEpochMilli()

        val futureSameDay = ReminderScheduler.nextDailyTriggerMillis(11, 25, nowAt1120, zone)
        val expectedToday = ZonedDateTime.of(2026, 12, 4, 11, 25, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expectedToday, futureSameDay)

        val passedToday = ReminderScheduler.nextDailyTriggerMillis(11, 20, nowAt1120, zone)
        val expectedTomorrow = ZonedDateTime.of(2026, 12, 5, 11, 20, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expectedTomorrow, passedToday)

        val noteTrigger = ReminderScheduler.computeNoteReminderMillis(LocalDate.of(2026, 12, 15), 9, 0, zone)
        assertTrue(noteTrigger > nowAt1120)
    }
}
