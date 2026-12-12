package com.example.huangli.data.local

import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.model.*

/** 版本化的固定字段格式；仅包含数字、枚举，不保存称呼，不依赖 Android JSON。 */
internal object PersonalBirthProfileCodec {
    fun encode(profile: PersonalBirthProfile): String = with(profile) {
        listOf("2", enteredDate.calendar.name, enteredDate.year, enteredDate.month, enteredDate.day,
            if (enteredDate.isLeapMonth) "1" else "0", birthHour, birthMinute, gender.name,
            marriageStatus.name, marriageYear?.toString().orEmpty()).joinToString("|")
    }

    fun decode(raw: String?): PersonalBirthProfile? = runCatching {
        if (raw == null) return null
        val fields = raw.split('|')
        require((fields.size == 9 && fields[0] == "1") || (fields.size == 11 && fields[0] == "2"))
        require(fields[5] == "0" || fields[5] == "1")
        val base = BirthProfileCalendar.create(
            BirthDateInput(BirthCalendarType.valueOf(fields[1]), fields[2].toInt(), fields[3].toInt(), fields[4].toInt(), fields[5] == "1"),
            fields[6].toInt(), fields[7].toInt(), BaziGender.valueOf(fields[8]),
        )
        if (fields[0] == "1") base else base.copy(
            marriageStatus = MarriageStatus.valueOf(fields[9]),
            marriageYear = fields[10].toIntOrNull(),
        )
    }.getOrNull()
}
