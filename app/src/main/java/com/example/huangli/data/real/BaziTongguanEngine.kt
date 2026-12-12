package com.example.huangli.data.real

internal data class TongguanAnalysis(val element: String, val reason: String)

/** 在主要矛盾两端之间寻找可连续相生的通关五行。 */
internal object BaziTongguanEngine {
    fun analyze(dayElement: String, strength: BaziStrengthCalculation): TongguanAnalysis {
        val dominant = strength.dominantAdverse
        return when {
            strength.result.level.isWeakSide && dominant == RoleGroup.OFFICER -> {
                val resource = BaziTenGodEngine.generatedBy(dayElement)
                TongguanAnalysis(resource, "官杀克身，以@ResourceText${resource}承官杀之气并转生日主")
            }
            strength.result.level.isWeakSide && dominant == RoleGroup.OUTPUT -> {
                val resource = BaziTenGodEngine.generatedBy(dayElement)
                TongguanAnalysis(resource, "$resource 可制约过旺食伤，同时回生日主")
            }
            strength.result.level.isWeakSide && dominant == RoleGroup.WEALTH -> {
                TongguanAnalysis(dayElement, "$dayElement 比劫先承接财星压力，使日主具备任财能力")
            }
            strength.result.level.isStrongSide -> {
                val output = BaziRuleConfig.generates.getValue(dayElement)
                TongguanAnalysis(output, "$dayElement 旺，以$output 顺泄日主之气，避免直接逆克造成阻滞")
            }
            else -> {
                val weakest = strength.elementPowers.minBy { it.value }.key
                TongguanAnalysis(weakest, "原局接近中和，补足生克链中相对薄弱的$weakest 以助流通")
            }
        }
    }

    private const val ResourceText = "印星"
}
