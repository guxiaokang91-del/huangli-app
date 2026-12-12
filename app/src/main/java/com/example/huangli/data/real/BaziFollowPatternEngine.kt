package com.example.huangli.data.real

internal data class FollowPatternAnalysis(val result: String, val evidence: List<String>)

/** 从格是独立门槛判断；本模块只给出“不从”或“从格候选”，不以身弱直接定从。 */
internal object BaziFollowPatternEngine {
    fun analyze(strength: BaziStrengthCalculation): FollowPatternAnalysis {
        val result = strength.result
        val noStrongSupport = !result.deZhu && strength.supportPower <= strength.adversePower * 0.35
        val adverseMomentum = strength.rolePowers
            .filterKeys { it in setOf(RoleGroup.OUTPUT, RoleGroup.WEALTH, RoleGroup.OFFICER) }
            .values.sum() >= strength.supportPower * 2.0
        val conditions = listOf(
            !result.deLing,
            result.strongRootCount == 0,
            noStrongSupport,
            adverseMomentum,
            result.level.isWeakSide,
        )
        val evidence = listOf(
            "月令：${if (result.deLing) "日主得令" else "日主不得令"}",
            "强根：${result.strongRootCount} 个；弱根：${result.weakRootCount} 个",
            "印比有效力${strength.supportPower.format2()}，财官食伤有效力${strength.adversePower.format2()}",
            "${if (noStrongSupport) "未见有力印比" else "仍有有力印比，不能轻弃日主"}",
        )
        return if (conditions.all { it }) {
            FollowPatternAnalysis("从格候选", evidence + "满足从弱候选门槛；从格有流派差异，仅标候选")
        } else {
            FollowPatternAnalysis("不从", evidence + "存在根气、生扶或气势门槛未满足，不以身弱强定从格")
        }
    }

    private fun Double.format2() = "%.2f".format(this)
}
