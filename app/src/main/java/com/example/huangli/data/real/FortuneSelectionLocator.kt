package com.example.huangli.data.real

import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.domain.model.BaziChart
import java.time.LocalDate
import kotlin.math.abs

data class FortuneSelectionIndices(
    val decadeIndex: Int,
    val annualIndex: Int,
    val monthIndex: Int,
    val dayIndex: Int,
    val exactDate: Boolean,
)

/** 在已排出的大运时间轴中定位指定民用日期，月份仍以节气月边界为准。 */
object FortuneSelectionLocator {
    fun locate(chart: BaziChart, calculator: BaziCalculator, date: LocalDate): FortuneSelectionIndices {
        data class AnnualPosition(val decadeIndex: Int, val annualIndex: Int)

        val positions = chart.luckCycle.decades.flatMapIndexed { decadeIndex, decade ->
            decade.annualFortunes.indices.map { annualIndex -> AnnualPosition(decadeIndex, annualIndex) }
        }
        require(positions.isNotEmpty()) { "大运流年资料不能为空" }
        val ordered = positions.sortedWith(
            compareBy<AnnualPosition> {
                val year = chart.luckCycle.decades[it.decadeIndex].annualFortunes[it.annualIndex].year
                when (year) {
                    date.year -> 0
                    date.year - 1 -> 1
                    else -> 2 + abs(year - date.year)
                }
            }.thenBy { it.decadeIndex }.thenBy { it.annualIndex },
        )

        ordered.forEach { position ->
            val decade = chart.luckCycle.decades[position.decadeIndex]
            val annual = decade.annualFortunes[position.annualIndex]
            val first = calculator.calculateFortuneSelection(chart, decade, annual, 0, 0)
            val monthIndex = first.months.indexOfFirst { date >= it.startDate && date <= it.endDate }
            if (monthIndex >= 0) {
                val month = calculator.calculateFortuneSelection(chart, decade, annual, monthIndex, 0)
                val dayIndex = month.days.indexOfFirst { it.date == date }.coerceAtLeast(0)
                return FortuneSelectionIndices(position.decadeIndex, position.annualIndex, monthIndex, dayIndex, true)
            }
        }

        val fallback = ordered.first()
        return FortuneSelectionIndices(fallback.decadeIndex, fallback.annualIndex, 0, 0, false)
    }
}
