package com.example.huangli.data.real.election

import com.example.huangli.data.real.BaziProfileAnalyzer
import com.example.huangli.data.real.BaziTenGodEngine
import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.domain.model.SavedBazi
import com.tyme.sixtycycle.SixtyCycle
import com.tyme.solar.SolarTime
import java.time.LocalDate

internal data class ElectionNatal(val label: String, val pillars: List<String>, val summary: String)
internal data class ElectionPersonalMatch(val notes: List<String>, val hasClash: Boolean, val hasFourStrike: Boolean)

/** 原局固定；只对照候选日时，不将候选日期当作出生日期。 */
internal object NatalCompatibilityRules {
    fun prepare(saved: SavedBazi): ElectionNatal {
        val date = LocalDate.parse(saved.birthDate)
        val eight = SolarTime.fromYmdHms(date.year, date.monthValue, date.dayOfMonth, saved.birthHour, saved.birthMinute, 0).sixtyCycleHour.eightChar
        val cycles = listOf(eight.year, eight.month, eight.day, eight.hour)
        val profile = BaziProfileAnalyzer.analyze(cycles, eight.day.heavenStem)
        return ElectionNatal(
            "${saved.label} · ${saved.birthDate} ${"%02d:%02d".format(saved.birthHour, saved.birthMinute)}",
            cycles.map { it.name },
            "日主${eight.day.heavenStem.name}，${profile.strength.level.displayName}；原局综合用${profile.useGod.comprehensiveUseGod}、喜${profile.useGod.comprehensiveJoyGod}（原局参考，未用作择日分数）",
        )
    }

    fun compare(natals: List<ElectionNatal>, candidate: List<String>): ElectionPersonalMatch {
        var hasClash = false
        var hasFourStrike = false
        val notes = buildList {
            natals.forEach { natal ->
                add("${natal.label}：${natal.summary}")
                TraditionalPersonalRuleEngine.fourStrike(
                    natalYearBranch = natal.pillars[0].takeLast(1),
                    currentYearBranch = candidate[0].takeLast(1),
                    currentDayBranch = candidate[2].takeLast(1),
                )?.let { match ->
                    hasFourStrike = true
                    add("${natal.label}：${match.title}；${match.message} 依据：${match.evidence}")
                }
                val dayStem = natal.pillars[2].take(1)
                listOf(2 to "候选日", 3 to "候选时").forEach { (index, label) ->
                    val cycle = SixtyCycle.fromName(candidate[index])
                    val branch = cycle.earthBranch.name
                    add("${natal.label}：$label${candidate[index]}，天干为${BaziTenGodEngine.tenGod(dayStem, cycle.heavenStem.name)}")
                    natal.pillars.forEachIndexed { natalIndex, pillar ->
                        val other = pillar.takeLast(1)
                        val pair = setOf(branch, other)
                        val relations = buildList {
                            if (pair in clashes) {
                                add("相冲")
                                if (natalIndex == 0 || natalIndex == 2) hasClash = true
                            }
                            if (pair in harms) add("相害")
                            if (pair in breaks) add("相破")
                            if (pair == setOf("子", "卯")) add("相刑")
                            if (branch == other && branch in setOf("辰", "午", "酉", "亥")) add("自刑")
                            if (pair in combinations) add("六合（未据此判化）")
                        }
                        if (relations.isNotEmpty()) add("${natal.label}：$label$branch 与原局${titles[natalIndex]}$other ${relations.joinToString("、")}")
                    }
                }
            }
        }
        return ElectionPersonalMatch(notes, hasClash, hasFourStrike)
    }

    private val titles = listOf("年支", "月支", "日支", "时支")
    private val clashes = pairs("子午", "丑未", "寅申", "卯酉", "辰戌", "巳亥")
    private val harms = pairs("子未", "丑午", "寅巳", "卯辰", "申亥", "酉戌")
    private val breaks = pairs("子酉", "午卯", "巳申", "寅亥", "辰丑", "戌未")
    private val combinations = pairs("子丑", "寅亥", "卯戌", "辰酉", "巳申", "午未")
    private fun pairs(vararg values: String) = values.map { it.map(Char::toString).toSet() }.toSet()
}
