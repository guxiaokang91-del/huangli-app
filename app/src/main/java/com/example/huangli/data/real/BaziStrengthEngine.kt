package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrengthResult
import com.tyme.sixtycycle.SixtyCycle

internal data class BaziStrengthCalculation(
    val result: DayMasterStrengthResult,
    val rolePowers: Map<RoleGroup, Double>,
    val elementPowers: Map<String, Double>,
    val supportPower: Double,
    val adversePower: Double,
    val interaction: BaziInteractionResult,
) {
    val dominantAdverse: RoleGroup?
        get() = rolePowers.filterKeys { it !in setOf(RoleGroup.PEER, RoleGroup.RESOURCE) }
            .maxByOrNull { it.value }?.key
}

/** 与排盘 App（03-BaziPaipanApp）完全一致的学术派旺衰计算入口。 */
internal object BaziStrengthEngine {
    fun calculate(
        cycles: List<SixtyCycle>,
        dayStem: String,
        branchWeights: List<Double> = BaziRuleConfig.branchPositionWeights,
        stemWeights: Map<Int, Double> = BaziRuleConfig.stemPositionWeights,
        labels: List<String> = listOf("年", "月", "日", "时"),
    ): BaziStrengthCalculation {
        require(cycles.size >= 4 && cycles.size == branchWeights.size && labels.size == cycles.size)
        require(stemWeights.keys.all { it in cycles.indices && it != 2 }) { "日干不计入普通力量" }
        require(branchWeights.all { it > 0.0 } && stemWeights.values.all { it > 0.0 })
        return PaipanAlignedEngine.calculateStrength(cycles, dayStem, labels)
    }
}
