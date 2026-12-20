package com.example.huangli.domain

import com.example.huangli.domain.model.NoteBatchGenerator
import com.example.huangli.domain.model.NoteRepeatMode
import com.tyme.solar.SolarDay
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LunarNoteBatchGeneratorTest {

    @Test
    fun lunarYearlyGeneratesExactChineseNewYearDatesAcrossFiveYears() {
        // 2027-02-06 is 农历丁未年正月初一 (Chinese New Year 2027)
        val anchor = LocalDate.of(2027, 2, 6)
        val dates = NoteBatchGenerator.generateDates(anchor, NoteRepeatMode.LUNAR_YEARLY, count = 5)
        assertEquals(5, dates.size)
        dates.forEach { d ->
            val lunar = SolarDay.fromYmd(d.year, d.monthValue, d.dayOfMonth).lunarDay
            assertEquals(1, lunar.lunarMonth.month)
            assertEquals(1, lunar.day)
        }
        assertEquals("每年农历正月初一", NoteBatchGenerator.buildRuleLabel(NoteRepeatMode.LUNAR_YEARLY, anchor))
    }

    @Test
    fun lunarMonthlyGeneratesTwelveConsecutiveLunarFirstDays() {
        val anchor = LocalDate.of(2027, 2, 6)
        val dates = NoteBatchGenerator.generateDates(anchor, NoteRepeatMode.LUNAR_MONTHLY, count = 12)
        assertEquals(12, dates.size)
        dates.forEach { d ->
            val lunar = SolarDay.fromYmd(d.year, d.monthValue, d.dayOfMonth).lunarDay
            assertEquals(1, lunar.day)
        }
        assertTrue(dates.last().isAfter(dates.first()))
        assertEquals("每月农历初一", NoteBatchGenerator.buildRuleLabel(NoteRepeatMode.LUNAR_MONTHLY, anchor))
    }
}
