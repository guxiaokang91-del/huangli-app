package com.example.huangli.data.real.election

import com.example.huangli.domain.model.ElectionGrade
import com.example.huangli.domain.model.ElectionVerdict

/** 事项三态匹配；未知不推断成宜，明确忌优先。 */
internal object ActivitySuitabilityRules {
    const val VERSION = "election-1.1-tyme-1.5.1-four-strike-v1"
    private val blanketAvoid = setOf("诸事不宜", "諸事不宜")
    private val remainingOnly = setOf("馀事勿取", "余事勿取", "餘事勿取")

    fun verdict(term: String, suitable: List<String>, avoid: List<String>): ElectionVerdict = when {
        term in avoid || (suitable + avoid).any { it in blanketAvoid } -> ElectionVerdict.AVOID
        term in suitable -> ElectionVerdict.SUITABLE
        (suitable + avoid).any { it in remainingOnly } -> ElectionVerdict.AVOID
        else -> ElectionVerdict.UNKNOWN
    }

    fun grade(day: ElectionVerdict, hour: ElectionVerdict, yellow: Boolean, personalClash: Boolean, excludeClash: Boolean): ElectionGrade = when {
        day == ElectionVerdict.AVOID || hour == ElectionVerdict.AVOID -> ElectionGrade.REJECTED
        personalClash && excludeClash -> ElectionGrade.REJECTED
        day == ElectionVerdict.UNKNOWN && hour == ElectionVerdict.UNKNOWN -> ElectionGrade.INSUFFICIENT
        day == ElectionVerdict.SUITABLE && hour == ElectionVerdict.SUITABLE && yellow && !personalClash -> ElectionGrade.PREFERRED
        else -> ElectionGrade.ALTERNATIVE
    }
}
