package com.example.huangli.data.real

import com.example.huangli.domain.calculator.YijiRuleEngine
import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.model.RuleEvidence
import com.example.huangli.domain.model.YijiDecision
import com.example.huangli.domain.model.YijiResult
import com.example.huangli.domain.model.YijiRuleMetadata
import com.example.huangli.domain.model.YijiVerdict
import com.tyme.culture.Taboo
import com.tyme.sixtycycle.SixtyCycle

class TymeYijiRuleEngine : YijiRuleEngine {
    override fun evaluate(facts: CalendarFacts): YijiResult {
        val month = SixtyCycle.fromIndex(facts.monthCycleIndex)
        val day = SixtyCycle.fromIndex(facts.dayCycleIndex)
        val suitableNames = Taboo.getDayRecommends(month, day).map { it.name }.distinct()
        val avoidNames = Taboo.getDayAvoids(month, day).map { it.name }.distinct()
        val conflicts = suitableNames.toSet().intersect(avoidNames.toSet())
        val lookupKey = "月支${facts.monthBranch} × 日柱${facts.ganzhi.day}（序号${facts.dayCycleIndex}）"

        val suitable = suitableNames
            .filterNot(conflicts::contains)
            .map { name -> decision(name, YijiVerdict.SUITABLE, lookupKey, priority = 100) }
        val avoid = avoidNames.map { name ->
            decision(name, YijiVerdict.AVOID, lookupKey, priority = 200)
        }

        return YijiResult(
            decisions = suitable + avoid,
            metadata = YijiRuleMetadata(
                ruleSetId = RULE_SET_ID,
                providerName = "Tyme4j Taboo.dayTaboo",
                version = "1.5.1",
                sourceUrl = "https://github.com/6tail/tyme4j/blob/v1.5.1/src/main/java/com/tyme/culture/Taboo.java",
                lookupKey = lookupKey,
                method = "依据节令月支与当日六十甲子查询 Tyme 内置日宜忌固定表；不是个性化择日。",
                conflictPolicy = "先去重；同一事项同时命中宜和忌时，忌优先；未命中不作推断。",
                caveat = "宜忌属于传统民俗资料，不同通书流派可能不同，仅供文化参考。",
            ),
        )
    }

    private fun decision(
        name: String,
        verdict: YijiVerdict,
        lookupKey: String,
        priority: Int,
    ) = YijiDecision(
        displayName = name,
        verdict = verdict,
        evidence = RuleEvidence(
            ruleId = "$RULE_SET_ID:${verdict.name}:$name",
            explanation = "命中固定表：$lookupKey",
            source = "Tyme4j 1.5.1 Taboo.dayTaboo",
            priority = priority,
        ),
    )

    companion object {
        const val RULE_SET_ID = "tyme-day-taboo-1.5.1"
    }
}
