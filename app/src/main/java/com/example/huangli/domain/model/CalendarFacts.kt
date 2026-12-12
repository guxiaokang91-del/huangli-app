package com.example.huangli.domain.model

import java.time.LocalDate

/**
 * 一次性计算出的历法事实。宜忌规则只消费这些事实，不反向影响历法结果。
 */
data class CalendarFacts(
    val date: LocalDate,
    val lunarDate: LunarDate,
    val lunarMonthText: String,
    val lunarDayText: String,
    val ganzhi: Ganzhi,
    val yearCycleIndex: Int,
    val monthCycleIndex: Int,
    val dayCycleIndex: Int,
    val yearNaYinElement: String,
    val monthBranch: String,
    val zodiac: String,
    val solarTerm: String?,
    val festivals: List<String>,
    val taoFestivals: List<ReligiousFestival>,
    val buddhistFestivals: List<ReligiousFestival>,
    val details: DailyAlmanacDetails,
    val clash: String,
    val shaDirection: String,
    val pengZu: List<String>,
    val luckyDirections: List<String>,
    val hours: List<AlmanacHour>,
    val hourPillars: List<HourPillar>,
)
