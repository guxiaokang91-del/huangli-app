package com.example.huangli.domain.calculator

import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.model.AlmanacDaySummary
import java.time.LocalDate
import java.time.ZoneId

data class CalculationContext(
    val zoneId: ZoneId = ZoneId.of("Asia/Shanghai"),
)

data class CalendarAlgorithmMetadata(
    val providerName: String,
    val version: String,
    val sourceUrl: String,
    val license: String,
    val supportedYears: IntRange,
    val basis: String,
)

interface CalendarCalculator {
    val metadata: CalendarAlgorithmMetadata

    /** 同一日期的农历、节气和干支在一次调用中完成，避免交界口径不一致。 */
    fun calculate(date: LocalDate, context: CalculationContext = CalculationContext()): CalendarFacts

    /** 月览只需要少量字段；默认实现保证其他历法实现仍可工作，真实实现可覆盖为轻量路径。 */
    fun calculateSummary(date: LocalDate, context: CalculationContext = CalculationContext()): AlmanacDaySummary {
        val facts = calculate(date, context)
        return AlmanacDaySummary(
            date = facts.date,
            lunarDayText = facts.solarTerm
                ?: if (facts.lunarDate.day == 1) facts.lunarMonthText else facts.lunarDayText,
            marker = when {
                facts.festivals.isNotEmpty() -> "节"
                facts.solarTerm != null -> "气"
                else -> null
            },
            dayStem = facts.ganzhi.day.take(1),
            dayBranch = facts.ganzhi.day.drop(1).take(1),
            yearBranch = facts.ganzhi.year.drop(1).take(1),
        )
    }
}
