package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrength

internal data class FuyiAnalysis(
    val primaryElement: String,
    val secondaryElement: String,
    val reason: String,
)

/** 扶抑先识别失衡原因，再定用神，不使用“身弱固定喜印比”。 */
internal object BaziFuyiEngine {
    fun analyze(dayElement: String, strength: BaziStrengthCalculation): FuyiAnalysis {
        val level = strength.result.level
        if (level == DayMasterStrength.BALANCED) {
            val weakest = strength.elementPowers.minBy { it.value }.key
            return FuyiAnalysis(
                primaryElement = weakest,
                secondaryElement = flowHelperFor(weakest),
                reason = "日主中和，取原局相对薄弱且有助流通的$weakest 为先，不作“缺什么补什么”式定论",
            )
        }
        if (level.isWeakSide) {
            return when (strength.dominantAdverse) {
                RoleGroup.OFFICER -> {
                    val resource = BaziTenGodEngine.generatedBy(dayElement)
                    FuyiAnalysis(resource, dayElement, "官杀为主要失衡来源，先取${resource}印星化杀生身，再取${dayElement}比劫固身")
                }
                RoleGroup.OUTPUT -> {
                    val resource = BaziTenGodEngine.generatedBy(dayElement)
                    FuyiAnalysis(resource, dayElement, "食伤泄身最重，取${resource}印星制食伤并生身，${dayElement}比劫为辅")
                }
                RoleGroup.WEALTH -> {
                    val resource = BaziTenGodEngine.generatedBy(dayElement)
                    FuyiAnalysis(dayElement, resource, "财星耗身最重，先取${dayElement}比劫帮身任财，再取${resource}印星生身")
                }
                else -> {
                    val resource = BaziTenGodEngine.generatedBy(dayElement)
                    FuyiAnalysis(resource, dayElement, "日主偏弱且生扶不足，取${resource}印星疏导生身，${dayElement}比劫为辅")
                }
            }
        }

        val dominantSupport = listOf(RoleGroup.PEER, RoleGroup.RESOURCE)
            .maxBy { strength.rolePowers.getValue(it) }
        val output = BaziRuleConfig.generates.getValue(dayElement)
        val wealth = BaziRuleConfig.controls.getValue(dayElement)
        val officer = BaziTenGodEngine.controllerOf(dayElement)
        return when (dominantSupport) {
            RoleGroup.RESOURCE -> FuyiAnalysis(output, wealth, "印星生扶造成偏旺，先取$output 食伤泄秀，再取$wealth 财星耗身制印")
            else -> FuyiAnalysis(output, officer, "比劫根助造成偏旺，先取$output 食伤泄身，再取$officer 官杀约束比劫")
        }
    }

    private fun flowHelperFor(element: String) = BaziRuleConfig.generates.getValue(element)
}
