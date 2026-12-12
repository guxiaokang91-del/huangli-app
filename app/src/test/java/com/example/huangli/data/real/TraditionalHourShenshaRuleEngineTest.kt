package com.example.huangli.data.real

import com.example.huangli.domain.model.Ganzhi
import com.example.huangli.domain.model.HourPillar
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TraditionalHourShenshaRuleEngineTest {
    private val calculator = TymeCalendarCalculator()
    private val engine = TraditionalHourShenshaRuleEngine()

    @Test
    fun `jia day in yin month can match tianyi yuede and tiande independently`() {
        val base = calculator.calculate(LocalDate.of(2024, 6, 26))
        val facts = base.copy(
            ganzhi = Ganzhi(base.ganzhi.year, base.ganzhi.month, "甲子"),
            monthBranch = "寅",
            hourPillars = listOf(
                HourPillar("丑时", "01:00–02:59", "丙丑", "丙", "丑"),
                HourPillar("卯时", "05:00–06:59", "丁卯", "丁", "卯"),
                HourPillar("未时", "13:00–14:59", "戊未", "戊", "未"),
                HourPillar("申时", "15:00–16:59", "己申", "己", "申"),
            ),
        )

        val result = engine.evaluate(facts)

        fun namesAt(hour: String) = result.matchedHours
            .first { it.hourLabel == hour }
            .spirits
            .map { it.name }
        assertTrue(namesAt("丑时").containsAll(listOf("天乙贵人", "月德贵人")))
        assertTrue(namesAt("卯时").contains("天德贵人"))
        assertTrue(namesAt("未时").contains("天乙贵人"))
        assertTrue(result.matchedHours.flatMap { it.spirits }.all { it.evidence.isNotBlank() })
    }

    @Test
    fun `corrected tianyi formula maps xin day to yin and wu branches`() {
        val base = calculator.calculate(LocalDate.of(2024, 6, 26))
        val facts = base.copy(
            ganzhi = Ganzhi("乙卯", base.ganzhi.month, "辛巳"),
            monthBranch = "辰",
            hourPillars = listOf(
                HourPillar("丑时", "01:00–02:59", "己丑", "己", "丑"),
                HourPillar("寅时", "03:00–04:59", "庚寅", "庚", "寅"),
                HourPillar("午时", "11:00–12:59", "甲午", "甲", "午"),
            ),
        )

        val result = engine.evaluate(facts)
        val tianyiHours = result.matchedHours.filter { hour ->
            hour.spirits.any { it.name == "天乙贵人" }
        }.map { it.hourLabel }

        assertEquals(listOf("寅时", "午时"), tianyiHours)
        assertFalse(tianyiHours.contains("丑时"))
        assertTrue(result.metadata.caveat.contains("流派差异"))
        assertEquals(19, result.metadata.supportedSpiritNames.size)
        assertEquals(19, result.metadata.supportedSpiritNames.distinct().size)
    }
}
