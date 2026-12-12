package com.example.huangli.data.real

import com.example.huangli.domain.calculator.CalendarAlgorithmMetadata
import com.example.huangli.domain.calculator.CalendarCalculator
import com.example.huangli.domain.calculator.CalculationContext
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.model.CalendarFacts
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatedAlmanacRepositoryTest {
    private val repository = CalculatedAlmanacRepository(
        calendarCalculator = TymeCalendarCalculator(),
        yijiRuleEngine = TymeYijiRuleEngine(),
        hourShenshaRuleEngine = TraditionalHourShenshaRuleEngine(),
    )

    @Test
    fun `day result is real and carries rule provenance`() = runBlocking {
        val day = repository.getDay(LocalDate.of(2024, 6, 26))

        assertFalse(day.metadata.isMockData)
        assertEquals("Tyme4j", day.metadata.sourceName)
        assertEquals("1.5.1", day.metadata.algorithmVersion)
        assertEquals("tyme-day-taboo-1.5.1", day.metadata.ruleSetVersion)
        assertTrue(day.yiji.decisions.all { it.evidence.ruleId.isNotBlank() })
        assertEquals("common-auspicious-shensha-v2", day.hourShensha.metadata.ruleSetId)
        assertTrue(day.hourShensha.matchedHours.all { it.spirits.isNotEmpty() })
    }

    @Test
    fun `month result has every date and real lunar labels`() = runBlocking {
        val month = YearMonth.of(2024, 2)
        val days = repository.getMonth(month)

        assertEquals(29, days.size)
        assertEquals(month.atDay(1), days.first().date)
        assertEquals(month.atEndOfMonth(), days.last().date)
        assertTrue(days.all { !it.lunarDayText.contains("演示") })
        assertTrue(days.all { it.dayStem.length == 1 && it.dayBranch.length == 1 })
    }

    @Test
    fun `lightweight summaries preserve the full calendar display result`() {
        val calculator = TymeCalendarCalculator()
        val dates = generateSequence(LocalDate.of(2026, 1, 1)) { it.plusDays(1) }
            .takeWhile { it.year == 2026 }
            .toList() + listOf(
            LocalDate.of(2020, 1, 25),
            LocalDate.of(2023, 3, 22),
            LocalDate.of(2024, 4, 4),
        )
        dates.forEach { date ->
            val facts = calculator.calculate(date)
            assertEquals(
                AlmanacDaySummary(
                    date,
                    facts.solarTerm ?: if (facts.lunarDate.day == 1) facts.lunarDate.displayText.dropLast(2) else facts.lunarDate.displayText.takeLast(2),
                    when { facts.festivals.isNotEmpty() -> "节"; facts.solarTerm != null -> "气"; else -> null },
                    facts.ganzhi.day.take(1),
                    facts.ganzhi.day.takeLast(1),
                    facts.ganzhi.year.takeLast(1),
                ),
                calculator.calculateSummary(date),
            )
        }
    }

    @Test
    fun `month cache reuses summaries and never invokes full day calculation`() = runBlocking {
        val calculator = SummaryCountingCalculator()
        val cachedRepository = CalculatedAlmanacRepository(calculator, TymeYijiRuleEngine(), TraditionalHourShenshaRuleEngine())
        val month = YearMonth.of(2026, 11)
        val first = cachedRepository.getMonth(month)
        val second = cachedRepository.getMonth(month)
        assertSame(first, second)
        assertEquals(month.lengthOfMonth(), calculator.summaryCalls)
        assertEquals(0, calculator.fullCalls)
    }

    private class SummaryCountingCalculator : CalendarCalculator {
        var summaryCalls = 0
        var fullCalls = 0
        override val metadata = CalendarAlgorithmMetadata("test", "1", "", "", 1..9999, "test")
        override fun calculate(date: LocalDate, context: CalculationContext): CalendarFacts {
            fullCalls++
            error("月览不应调用完整日课")
        }
        override fun calculateSummary(date: LocalDate, context: CalculationContext): AlmanacDaySummary {
            summaryCalls++
            return AlmanacDaySummary(date, "初一", null, "甲", "子")
        }
    }
}
