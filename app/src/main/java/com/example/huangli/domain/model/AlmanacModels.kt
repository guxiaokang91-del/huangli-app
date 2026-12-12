package com.example.huangli.domain.model

import java.time.LocalDate

data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean,
    val displayText: String,
)

data class Ganzhi(
    val year: String,
    val month: String,
    val day: String,
)

enum class HourLuck {
    AUSPICIOUS,
    NEUTRAL,
    INAUSPICIOUS,
}

data class AlmanacHour(
    val label: String,
    val timeRange: String,
    val luck: HourLuck,
    val pillar: String = "",
    val heavenlyDeity: String = "",
    val eclipticType: String = "",
    val clash: String = "",
    val shaDirection: String = "",
    val suitable: List<String> = emptyList(),
    val avoid: List<String> = emptyList(),
)

data class ReligiousFestival(
    val name: String,
    val description: String,
    val dateBasis: String,
)

data class DailyAlmanacDetails(
    val taoDateText: String,
    val buddhistDateText: String,
    val constellation: String,
    val starMansion: String,
    val dayFetalGod: String,
    val monthFetalGod: String,
    val liuYao: String,
    val dayLu: String,
    val nineStar: String,
    val twelveDuty: String,
    val moonPhase: String,
    val julianDay: String,
    val threeYuanNineYun: String,
    val previousSolarTerm: String,
    val nextSolarTerm: String,
    val seasonalPeriod: String,
    val twelveDeity: String,
    val auspiciousGods: List<String>,
    val inauspiciousGods: List<String>,
    val phenology: String,
    val starMansionVerse: String,
)

data class AlmanacMetadata(
    val sourceName: String,
    val algorithmVersion: String,
    val ruleSetVersion: String,
    val isMockData: Boolean,
    val sourceUrl: String = "",
    val calendarBasis: String = "",
    val license: String = "",
    val notice: String = "",
)

data class AlmanacDay(
    val date: LocalDate,
    val lunarDate: LunarDate,
    val ganzhi: Ganzhi,
    val zodiac: String,
    val solarTerm: String?,
    val festivals: List<String>,
    val taoFestivals: List<ReligiousFestival>,
    val buddhistFestivals: List<ReligiousFestival>,
    val details: DailyAlmanacDetails,
    val yiji: YijiResult,
    val clash: String,
    val shaDirection: String,
    val pengZu: List<String>,
    val luckyDirections: List<String>,
    val hours: List<AlmanacHour>,
    val hourShensha: HourShenshaResult,
    val metadata: AlmanacMetadata,
) {
    val suitable: List<String>
        get() = yiji.suitable

    val avoid: List<String>
        get() = yiji.avoid
}

data class AlmanacDaySummary(
    val date: LocalDate,
    val lunarDayText: String,
    val marker: String?,
    val dayStem: String,
    val dayBranch: String,
    val yearBranch: String = "",
)
