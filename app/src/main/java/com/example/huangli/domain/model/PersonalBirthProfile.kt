package com.example.huangli.domain.model

import java.time.LocalDate

enum class BirthCalendarType(val displayName: String) {
    SOLAR("公历"), LUNAR("农历"),
}

enum class MarriageStatus(val displayName: String) {
    UNKNOWN("未设置"),
    UNMARRIED("未婚"),
    MARRIED("已婚"),
}

/** 保留用户的录入历法和闰月信息，不以换算后的公历覆盖原始资料。 */
data class BirthDateInput(
    val calendar: BirthCalendarType,
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean = false,
)

data class PersonalBirthProfile(
    val enteredDate: BirthDateInput,
    val solarDate: LocalDate,
    val birthHour: Int,
    val birthMinute: Int,
    val gender: BaziGender,
    val marriageStatus: MarriageStatus = MarriageStatus.UNKNOWN,
    val marriageYear: Int? = null,
) {
    init {
        require(birthHour in 0..23) { "出生小时应为 0—23" }
        require(birthMinute in 0..59) { "出生分钟应为 0—59" }
        require(marriageYear == null || marriageYear in solarDate.year..2200) { "结婚年份不能早于出生年份" }
        require(marriageStatus == MarriageStatus.MARRIED || marriageYear == null) { "只有已婚状态才能填写结婚年份" }
    }

    fun toRequest() = BaziRequest(solarDate, birthHour, birthMinute, gender)

    fun toSavedBazi(displayName: String = "") = SavedBazi(
        id = "personal:$solarDate|$birthHour|$birthMinute|${gender.name}",
        label = if (displayName.isBlank()) "我的命盘" else "我的命盘 · $displayName",
        birthDate = solarDate.toString(),
        birthHour = birthHour,
        birthMinute = birthMinute,
        gender = gender,
    )
}
