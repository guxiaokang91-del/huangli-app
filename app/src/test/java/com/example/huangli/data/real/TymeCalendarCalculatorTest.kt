package com.example.huangli.data.real

import com.example.huangli.domain.calculator.CalculationContext
import com.example.huangli.domain.model.HourLuck
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TymeCalendarCalculatorTest {
    private val calculator = TymeCalendarCalculator()

    @Test
    fun `2020 lunar new year maps to first day of first lunar month`() {
        val facts = calculator.calculate(LocalDate.of(2020, 1, 25))

        assertEquals(2020, facts.lunarDate.year)
        assertEquals(1, facts.lunarDate.month)
        assertEquals(1, facts.lunarDate.day)
        assertFalse(facts.lunarDate.isLeapMonth)
        assertEquals("正月初一", facts.lunarDate.displayText)
    }

    @Test
    fun `2023 leap second month boundary is preserved`() {
        val facts = calculator.calculate(LocalDate.of(2023, 3, 22))

        assertEquals(2, facts.lunarDate.month)
        assertEquals(1, facts.lunarDate.day)
        assertTrue(facts.lunarDate.isLeapMonth)
        assertEquals("闰二月初一", facts.lunarDate.displayText)
    }

    @Test
    fun `lunar new year eve rolls into first lunar month`() {
        val eve = calculator.calculate(LocalDate.of(2020, 1, 24))
        val newYear = calculator.calculate(LocalDate.of(2020, 1, 25))

        assertEquals("十二月三十", eve.lunarDate.displayText)
        assertEquals(2019, eve.lunarDate.year)
        assertEquals("正月初一", newYear.lunarDate.displayText)
        assertEquals(2020, newYear.lunarDate.year)
    }

    @Test
    fun `buddhist observance labels match the marked September examples`() {
        val twentyThird = calculator.calculate(LocalDate.of(2026, 9, 4))
        val fullMoon = calculator.calculate(LocalDate.of(2026, 9, 25))
        val guanYin = calculator.calculate(LocalDate.of(2026, 9, 26))

        assertTrue(twentyThird.buddhistFestivals.any { it.name == "十斋日" })
        assertTrue(twentyThird.buddhistFestivals.any { it.name == "六斋日" })
        assertTrue(fullMoon.buddhistFestivals.any { it.name == "朔望斋" })
        assertTrue(guanYin.buddhistFestivals.any { it.name == "观音斋" })
    }

    @Test
    fun `home exposes religious festivals instead of religious era dates`() {
        val facts = calculator.calculate(LocalDate.of(2026, 9, 5))

        assertFalse(facts.taoFestivals.any { it.name.contains("4723年") })
        assertFalse(facts.buddhistFestivals.any { it.name.contains("2570年") })
        assertTrue(facts.details.taoDateText.startsWith("4723年"))
        assertTrue(facts.details.buddhistDateText.startsWith("2570年"))
        assertEquals("下元九运", facts.details.threeYuanNineYun)
        assertEquals(13, facts.hours.size)
    }

    @Test
    fun `2023 leap second month exits into third month`() {
        val leapMonthEnd = calculator.calculate(LocalDate.of(2023, 4, 19))
        val thirdMonthStart = calculator.calculate(LocalDate.of(2023, 4, 20))

        assertTrue(leapMonthEnd.lunarDate.isLeapMonth)
        assertEquals(2, leapMonthEnd.lunarDate.month)
        assertEquals(29, leapMonthEnd.lunarDate.day)
        assertFalse(thirdMonthStart.lunarDate.isLeapMonth)
        assertEquals(3, thirdMonthStart.lunarDate.month)
        assertEquals(1, thirdMonthStart.lunarDate.day)
    }

    @Test
    fun `lichun boundary changes ganzhi year and solar month`() {
        val before = calculator.calculate(LocalDate.of(2024, 2, 3))
        val lichun = calculator.calculate(LocalDate.of(2024, 2, 4))

        assertEquals("癸卯", before.ganzhi.year)
        assertEquals("乙丑", before.ganzhi.month)
        assertEquals("甲辰", lichun.ganzhi.year)
        assertEquals("丙寅", lichun.ganzhi.month)
        assertEquals("立春", lichun.solarTerm)
    }

    @Test
    fun `jingzhe boundary changes the solar month pillar`() {
        val before = calculator.calculate(LocalDate.of(2024, 3, 4))
        val jingzhe = calculator.calculate(LocalDate.of(2024, 3, 5))

        assertEquals("丙寅", before.ganzhi.month)
        assertEquals("丁卯", jingzhe.ganzhi.month)
        assertEquals("惊蛰", jingzhe.solarTerm)
    }

    @Test
    fun `gregorian leap day keeps ganzhi days consecutive`() {
        val before = calculator.calculate(LocalDate.of(2024, 2, 28))
        val leapDay = calculator.calculate(LocalDate.of(2024, 2, 29))
        val after = calculator.calculate(LocalDate.of(2024, 3, 1))

        assertEquals((before.dayCycleIndex + 1) % 60, leapDay.dayCycleIndex)
        assertEquals((leapDay.dayCycleIndex + 1) % 60, after.dayCycleIndex)
    }

    @Test
    fun `qingming is exposed only on its term day`() {
        assertEquals("清明", calculator.calculate(LocalDate.of(2024, 4, 4)).solarTerm)
        assertEquals(null, calculator.calculate(LocalDate.of(2024, 4, 5)).solarTerm)
    }

    @Test
    fun `day view contains early and late zi while pillar rules keep twelve branches`() {
        val facts = calculator.calculate(LocalDate.of(2024, 6, 26))
        val hours = facts.hours

        assertEquals(13, hours.size)
        assertEquals("子时", hours.first().label)
        assertEquals("00:00–00:59", hours.first().timeRange)
        assertEquals("子时", hours.last().label)
        assertEquals("23:00–23:59", hours.last().timeRange)
        assertTrue(hours.all { it.luck != HourLuck.NEUTRAL })
        assertEquals(12, facts.hourPillars.size)
        assertEquals("子时", facts.hourPillars.first().hourLabel)
        assertEquals("亥时", facts.hourPillars.last().hourLabel)
        assertTrue(facts.hourPillars.all { it.pillar.length == 2 })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unsupported timezone is rejected instead of silently changing the result`() {
        calculator.calculate(
            LocalDate.of(2024, 6, 26),
            CalculationContext(zoneId = ZoneId.of("UTC")),
        )
    }
}
