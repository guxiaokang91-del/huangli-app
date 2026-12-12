package com.example.huangli.data.real

import com.example.huangli.domain.model.*
import com.tyme.lunar.LunarDay
import com.tyme.lunar.LunarMonth
import com.tyme.lunar.LunarYear
import com.tyme.solar.SolarDay
import java.time.LocalDate
import java.time.YearMonth

/** 出生日期换算只转换民用日期，23 点换日交给现有八字引擎处理。 */
object BirthProfileCalendar {
    val minSolarDate: LocalDate = LocalDate.of(1900, 1, 1)
    val maxSolarDate: LocalDate = LocalDate.of(2100, 12, 31)

    fun toSolar(input: BirthDateInput): LocalDate {
        require(input.month in 1..12) { "月份应为 1—12" }
        val date = when (input.calendar) {
            BirthCalendarType.SOLAR -> {
                require(input.year in 1900..2100) { "公历年份支持 1900—2100" }
                require(!input.isLeapMonth) { "公历没有闰月，请切换为农历或选择普通月份" }
                val count = YearMonth.of(input.year, input.month).lengthOfMonth()
                require(input.day in 1..count) { "公历 ${input.year} 年 ${input.month} 月只有 $count 天" }
                LocalDate.of(input.year, input.month, input.day)
            }
            BirthCalendarType.LUNAR -> {
                require(input.year in 1899..2100) { "农历年份支持 1899—2100，换算后公历须在 1900—2100 年内" }
                val leap = LunarYear.fromYear(input.year).leapMonth
                require(!input.isLeapMonth || leap == input.month) {
                    if (leap == 0) "农历 ${input.year} 年没有闰月" else "农历 ${input.year} 年为闰 $leap 月，不是闰 ${input.month} 月"
                }
                val month = if (input.isLeapMonth) -input.month else input.month
                val count = LunarMonth.fromYm(input.year, month).dayCount
                require(input.day in 1..count) { "农历此月只有 $count 天，请重新选择日期" }
                LunarDay.fromYmd(input.year, month, input.day).solarDay.let { LocalDate.of(it.year, it.month, it.day) }
            }
        }
        require(date in minSolarDate..maxSolarDate) { "换算后的公历日期须在 1900-01-01 至 2100-12-31 之间" }
        return date
    }

    fun fromSolar(date: LocalDate, calendar: BirthCalendarType): BirthDateInput {
        require(date in minSolarDate..maxSolarDate) { "公历日期超出支持范围" }
        if (calendar == BirthCalendarType.SOLAR) return BirthDateInput(calendar, date.year, date.monthValue, date.dayOfMonth)
        val lunar = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth).lunarDay
        return BirthDateInput(calendar, lunar.year, lunar.lunarMonth.month, lunar.day, lunar.lunarMonth.isLeap)
    }

    fun create(input: BirthDateInput, hour: Int, minute: Int, gender: BaziGender) =
        PersonalBirthProfile(input, toSolar(input), hour, minute, gender)

    /** 带符号月号：闰月为负数，只返回该年实际存在的月份。 */
    fun months(calendar: BirthCalendarType, year: Int): List<Int> = when (calendar) {
        BirthCalendarType.SOLAR -> { require(year in 1900..2100); (1..12).toList() }
        BirthCalendarType.LUNAR -> { require(year in 1899..2100); LunarYear.fromYear(year).months.map { it.monthWithLeap } }
    }

    fun dayCount(calendar: BirthCalendarType, year: Int, signedMonth: Int): Int {
        require(signedMonth in months(calendar, year)) { "请重新选择该年实际存在的月份" }
        return if (calendar == BirthCalendarType.SOLAR) YearMonth.of(year, signedMonth).lengthOfMonth()
        else LunarMonth.fromYm(year, signedMonth).dayCount
    }

    fun monthLabel(calendar: BirthCalendarType, signedMonth: Int): String =
        if (calendar == BirthCalendarType.SOLAR) "${signedMonth}月"
        else (if (signedMonth < 0) "闰" else "") + LunarMonth.NAMES[kotlin.math.abs(signedMonth) - 1]

    fun dayLabel(calendar: BirthCalendarType, day: Int): String =
        if (calendar == BirthCalendarType.LUNAR && day in 1..30) LunarDay.NAMES[day - 1] else "${day}日"

    fun format(input: BirthDateInput): String =
        "${input.calendar.displayName} ${input.year}年${monthLabel(input.calendar, if (input.isLeapMonth) -input.month else input.month)}${dayLabel(input.calendar, input.day)}"
}
