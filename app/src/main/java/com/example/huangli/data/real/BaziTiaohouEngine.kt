package com.example.huangli.data.real

import com.tyme.sixtycycle.SixtyCycle

internal data class TiaohouAnalysis(
    val primaryStem: String,
    val secondaryStem: String,
    val thirdStem: String,
    val status: String,
    val reason: String,
)

internal object BaziTiaohouEngine {
    fun analyze(cycles: List<SixtyCycle>, dayStem: String, strength: BaziStrengthCalculation, climateMonthBranch: String? = null): TiaohouAnalysis {
        val monthBranch = climateMonthBranch ?: cycles[1].earthBranch.name
        val rule = TiaohouRules.get(dayStem, monthBranch)
        val visibleAndHidden = buildList {
            cycles.forEach { cycle ->
                add(cycle.heavenStem.name)
                addAll(BaziRuleConfig.branches.getValue(cycle.earthBranch.name).hidden.map { it.stem })
            }
        }
        val primaryElement = BaziTenGodEngine.elementOfStem(rule.primary)
        val total = strength.elementPowers.values.sum().coerceAtLeast(0.01)
        val primaryShare = strength.elementPowers.getValue(primaryElement) / total
        val seen = rule.primary in visibleAndHidden
        val scope = if (cycles.size == 4) "原局" else "当前组合"
        val status = when {
            seen && primaryShare >= BaziRuleConfig.overloadShare -> "${scope}已见，但${primaryElement}势已偏重，慎再增"
            seen -> "${scope}已见，仍需结合力量判断"
            else -> "${scope}未见，可列入调候候选"
        }
        val sequence = listOf(rule.primary, rule.secondary, rule.third).filter(String::isNotBlank).joinToString("、")
        return TiaohouAnalysis(
            primaryStem = rule.primary,
            secondaryStem = rule.secondary.ifBlank { "—" },
            thirdStem = rule.third.ifBlank { "—" },
            status = status,
            reason = (if (climateMonthBranch == null) "$dayStem 日生$monthBranch 月" else "$dayStem 日主，当期$monthBranch 节气月调候") + "，调候次序为$sequence。${rule.note}；调候不直接等于扶抑喜忌",
        )
    }
}
