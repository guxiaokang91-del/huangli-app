package com.example.huangli.data.real.election

import com.tyme.culture.Taboo
import com.tyme.solar.SolarTime
import java.time.LocalDate
import java.time.LocalDateTime

internal data class ElectionSnapshot(
    val pillars: List<String>, val lunarText: String, val deity: String, val yellow: Boolean,
    val dayYi: List<String>, val dayJi: List<String>, val hourYi: List<String>, val hourJi: List<String>,
)

/** 择日统一使用精确时刻：立春换年、节令换月、23点换八字日。 */
internal object ElectionCalendarAdapter {
    fun snapshot(time: LocalDateTime): ElectionSnapshot {
        val solar = time.toSolar()
        val cycle = solar.sixtyCycleHour
        val lunarDay = solar.lunarHour.lunarDay
        return ElectionSnapshot(
            listOf(cycle.year.name, cycle.month.name, cycle.day.name, cycle.sixtyCycle.name),
            lunarDay.lunarMonth.name + lunarDay.name,
            cycle.twelveStar.name,
            cycle.twelveStar.ecliptic.name == "黄道",
            Taboo.getDayRecommends(cycle.month, cycle.day).map { it.name },
            Taboo.getDayAvoids(cycle.month, cycle.day).map { it.name },
            cycle.recommends.map { it.name }, cycle.avoids.map { it.name },
        )
    }

    fun intervals(date: LocalDate, startHour: Int, endHour: Int): List<Pair<LocalDateTime, LocalDateTime>> {
        val dayStart = date.atStartOfDay()
        val start = dayStart.plusHours(startHour.toLong())
        val end = dayStart.plusHours(endHour.toLong())
        val points = sortedSetOf(start, end)
        (1..23 step 2).map { dayStart.plusHours(it.toLong()) }
            .filter { it > start && it < end }.forEach(points::add)
        val nextTerm = dayStart.toSolar().term.next(1).julianDay.solarTime.toLocal()
        if (nextTerm > start && nextTerm < end) points.add(nextTerm)
        return points.toList().zipWithNext()
    }

    private fun LocalDateTime.toSolar() = SolarTime.fromYmdHms(year, monthValue, dayOfMonth, hour, minute, second)
    private fun SolarTime.toLocal() = LocalDateTime.of(year, month, day, hour, minute, second)
}
