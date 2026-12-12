package com.example.huangli.data.real

import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.domain.model.TraditionalNoticeLevel
import com.example.huangli.domain.model.TraditionalRuleNotice
import com.tyme.solar.SolarTime
import java.time.LocalDate

data class FourStrikeMatch(
    val natalYearBranch: String,
    val zodiac: String,
    val tabooBranch: String,
    val yearMatched: Boolean,
    val dayMatched: Boolean,
) {
    val title: String get() = when {
        yearMatched && dayMatched -> "刑四墓 · 四击年与四击日"
        dayMatched -> "刑四墓 · 四击日"
        else -> "刑四墓 · 四击年"
    }

    val message: String get() = buildString {
        append("你的年支为$natalYearBranch（生肖$zodiac），对应忌支为$tabooBranch。")
        if (yearMatched) append("当前流年年支为$tabooBranch；")
        if (dayMatched) append("当前流日日支为$tabooBranch；")
        append("传统四击规则建议重大出行、迁移、搬家、签约、诉讼开庭等另择时间。")
    }

    val evidence: String get() = "$natalYearBranch 属于${TraditionalPersonalRuleEngine.groupFor(natalYearBranch)}组，按表对应$tabooBranch；" +
        listOfNotNull(if (yearMatched) "流年支$tabooBranch 命中" else null, if (dayMatched) "流日支$tabooBranch 命中" else null).joinToString("，")
}

/** 用户提供的“子水心理象”与“四击日/刑四墓”独立规则表。 */
object TraditionalPersonalRuleEngine {
    const val VERSION = "personal-traditional-v1"

    private val fourStrikeTable = mapOf(
        "亥" to "未", "子" to "未", "丑" to "未",
        "寅" to "戌", "卯" to "戌", "辰" to "戌",
        "巳" to "丑", "午" to "丑", "未" to "丑",
        "申" to "辰", "酉" to "辰", "戌" to "辰",
    )
    private val zodiacs = "子丑寅卯辰巳午未申酉戌亥".map(Char::toString)
        .zip(listOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")).toMap()

    fun natalPsychology(branches: List<String>): List<TraditionalRuleNotice> {
        val directZi = "子" in branches
        val archesZi = "申" in branches && "辰" in branches
        if (!directZi && !archesZi) return emptyList()
        val evidence = buildList {
            if (directZi) add("原局地支见子")
            if (archesZi) add("原局同时见申、辰，按本规则作申辰拱子")
        }.joinToString("；")
        return listOf(
            TraditionalRuleNotice(
                title = "子水心理象",
                message = "传统命理取敏感、谨慎、内心容易不安或恐惧之象。宜作为情绪觉察提醒，不是医学心理诊断。",
                evidence = evidence,
                ruleId = "zi-fear:natal",
                level = TraditionalNoticeLevel.CAUTION,
            ),
        )
    }

    fun annualPsychology(natalBranches: List<String>, annualBranch: String): List<TraditionalRuleNotice> {
        val reasons = buildList {
            if (annualBranch == "子") add("流年支为子")
            if (annualBranch == "申" && "辰" in natalBranches) add("流年申与原局辰构成申辰拱子")
            if (annualBranch == "辰" && "申" in natalBranches) add("流年辰与原局申构成申辰拱子")
            if (annualBranch == "子" && "申" in natalBranches && "辰" in natalBranches) {
                add("流年子补齐原局申辰，形成申子辰三合结构；是否化水仍另查合化条件")
            }
        }
        if (reasons.isEmpty()) return emptyList()
        return listOf(
            TraditionalRuleNotice(
                title = "流年子水心理提醒",
                message = "这一流年按传统规则较容易出现顾虑增多、内心不安或恐惧感。重要决定宜放慢，先核实信息并稳定情绪。",
                evidence = reasons.distinct().joinToString("；"),
                ruleId = "zi-fear:annual",
                level = TraditionalNoticeLevel.CAUTION,
            ),
        )
    }

    fun fourStrike(natalYearBranch: String, currentYearBranch: String, currentDayBranch: String): FourStrikeMatch? {
        val taboo = fourStrikeTable[natalYearBranch] ?: return null
        val yearMatched = currentYearBranch == taboo
        val dayMatched = currentDayBranch == taboo
        return if (yearMatched || dayMatched) FourStrikeMatch(
            natalYearBranch, zodiacs.getValue(natalYearBranch), taboo, yearMatched, dayMatched,
        ) else null
    }

    fun tabooBranch(natalYearBranch: String): String? = fourStrikeTable[natalYearBranch]

    fun birthYearBranch(saved: SavedBazi): String {
        val date = LocalDate.parse(saved.birthDate)
        return SolarTime.fromYmdHms(date.year, date.monthValue, date.dayOfMonth, saved.birthHour, saved.birthMinute, 0)
            .sixtyCycleHour.eightChar.year.earthBranch.name
    }

    internal fun groupFor(branch: String): String = when (branch) {
        in setOf("亥", "子", "丑") -> "亥子丑"
        in setOf("寅", "卯", "辰") -> "寅卯辰"
        in setOf("巳", "午", "未") -> "巳午未"
        in setOf("申", "酉", "戌") -> "申酉戌"
        else -> error("未知地支：$branch")
    }
}
