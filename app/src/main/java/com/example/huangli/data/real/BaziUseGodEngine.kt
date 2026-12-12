package com.example.huangli.data.real

import com.example.huangli.domain.model.BaziPattern
import com.example.huangli.domain.model.BaziUseGodAnalysis
import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.ElementUseScore
import com.tyme.sixtycycle.SixtyCycle
import kotlin.math.abs

/** 扶抑、调候、通关、格局四层合成，并对五行逐一模拟后排序。 */
internal object BaziUseGodEngine {
    fun analyze(
        cycles: List<SixtyCycle>,
        dayStem: String,
        pattern: BaziPattern,
        strength: BaziStrengthCalculation,
        climateMonthBranch: String? = null,
    ): BaziUseGodAnalysis {
        val dayElement = BaziTenGodEngine.elementOfStem(dayStem)
        val follow = BaziFollowPatternEngine.analyze(strength)
        val fuyi = BaziFuyiEngine.analyze(dayElement, strength)
        val tiaohou = BaziTiaohouEngine.analyze(cycles, dayStem, strength, climateMonthBranch)
        val tongguan = BaziTongguanEngine.analyze(dayElement, strength)
        val ranking = simulateElements(dayElement, pattern, strength, fuyi, tiaohou, tongguan, if (cycles.size == 4) "原局" else "当前组合")
            .sortedByDescending { it.score }
            .mapIndexed { index, item -> item.copy(role = RANK_ROLES[index]) }

        return BaziUseGodAnalysis(
            followPattern = follow.result,
            followEvidence = follow.evidence,
            fuyiUseGod = fuyi.primaryElement,
            fuyiJoyGod = fuyi.secondaryElement,
            fuyiReason = fuyi.reason,
            tiaohouPrimary = tiaohou.primaryStem,
            tiaohouSecondary = tiaohou.secondaryStem,
            tiaohouThird = tiaohou.thirdStem,
            tiaohouStatus = tiaohou.status,
            tiaohouReason = tiaohou.reason,
            tongguanUseGod = tongguan.element,
            tongguanReason = tongguan.reason,
            comprehensiveUseGod = ranking[0].element,
            comprehensiveJoyGod = ranking[1].element,
            ranking = ranking,
            interactionEvidence = strength.interaction.evidence,
            transformationEvidence = strength.interaction.transformationEvidence,
        )
    }

    private fun simulateElements(
        dayElement: String,
        pattern: BaziPattern,
        strength: BaziStrengthCalculation,
        fuyi: FuyiAnalysis,
        tiaohou: TiaohouAnalysis,
        tongguan: TongguanAnalysis,
        scope: String,
    ): List<ElementUseScore> {
        val totalElementPower = strength.elementPowers.values.sum().coerceAtLeast(0.01)
        // 与旺衰结论使用同一分母，包含月令独立修正，避免五行模拟低估月令影响。
        val baseMagnitude = (strength.result.effectiveSupportPower + strength.result.effectiveAdversePower).coerceAtLeast(1.0)
        val primaryTiaohouElement = BaziTenGodEngine.elementOfStem(tiaohou.primaryStem)
        val secondaryTiaohouElement = tiaohou.secondaryStem.takeUnless { it == "—" }
            ?.let(BaziTenGodEngine::elementOfStem)
        val thirdTiaohouElements = tiaohou.thirdStem.split("、")
            .filter { it in BaziRuleConfig.stems }
            .map(BaziTenGodEngine::elementOfStem)
            .toSet()

        return ELEMENTS.map { element ->
            val group = BaziTenGodEngine.roleGroupForElement(dayElement, element)
            val effect = BaziRuleConfig.roleEffects.getValue(group) * BaziRuleConfig.simulatedElementPower
            val newIndex = (strength.result.weightedIndex * baseMagnitude + effect) /
                (baseMagnitude + abs(effect))
            val improvement = abs(strength.result.weightedIndex) - abs(newIndex)
            var fuyiScore = 50.0 + improvement * 125.0
            if (element == fuyi.primaryElement) fuyiScore += 32.0
            if (element == fuyi.secondaryElement) fuyiScore += 18.0
            if (strength.result.level == DayMasterStrength.BALANCED && abs(newIndex) > abs(strength.result.weightedIndex) + 0.12) {
                fuyiScore -= 22.0
            }
            fuyiScore = fuyiScore.coerceIn(0.0, 100.0)

            val tiaohouScore = when (element) {
                primaryTiaohouElement -> 100.0
                secondaryTiaohouElement -> 70.0
                in thirdTiaohouElements -> 50.0
                else -> 24.0
            }
            val tongguanScore = when {
                element == tongguan.element -> 96.0
                BaziRuleConfig.generates.getValue(element) == tongguan.element -> 58.0
                BaziRuleConfig.generates.getValue(tongguan.element) == element -> 52.0
                else -> 28.0
            }
            val patternScore = patternScore(element, group, pattern, fuyi, strength)
            val penalties = mutableListOf<String>()
            var penaltyValue = 0.0
            val originalShare = strength.elementPowers.getValue(element) / totalElementPower
            if (originalShare >= BaziRuleConfig.overloadShare) {
                penaltyValue += BaziRuleConfig.overloadPenalty
                penalties += "$element ${scope}占比${(originalShare * 100).toInt()}%，再增有过旺风险 -${BaziRuleConfig.overloadPenalty.toInt()}"
            }
            if (breaksPattern(group, pattern)) {
                penaltyValue += BaziRuleConfig.patternBreakPenalty
                penalties += "可能损伤${pattern.name} -${BaziRuleConfig.patternBreakPenalty.toInt()}"
            }
            val weights = BaziRuleConfig.simulationWeights
            val totalScore = fuyiScore * weights.getValue("扶抑") +
                tiaohouScore * weights.getValue("调候") +
                tongguanScore * weights.getValue("通关") +
                patternScore * weights.getValue("格局") - penaltyValue
            val explanation = "$element 为${group.displayName}；模拟增加后旺衰指数${newIndex.sign2()}，" +
                "扶抑${fuyiScore.int()}、调候${tiaohouScore.int()}、通关${tongguanScore.int()}、格局${patternScore.int()}"
            ElementUseScore(
                element = element,
                score = totalScore.coerceIn(0.0, 100.0),
                role = "",
                fuyiScore = fuyiScore,
                tiaohouScore = tiaohouScore,
                tongguanScore = tongguanScore,
                patternScore = patternScore,
                penalties = penalties,
                explanation = explanation,
            )
        }
    }

    private fun patternScore(
        element: String,
        group: RoleGroup,
        pattern: BaziPattern,
        fuyi: FuyiAnalysis,
        strength: BaziStrengthCalculation,
    ): Double = when {
        element == fuyi.primaryElement -> 88.0
        element == fuyi.secondaryElement -> 72.0
        strength.result.level.isStrongSide && group in setOf(RoleGroup.OUTPUT, RoleGroup.WEALTH, RoleGroup.OFFICER) -> 68.0
        strength.result.level.isWeakSide && group in setOf(RoleGroup.RESOURCE, RoleGroup.PEER) -> 65.0
        pattern.name == "无正八格" -> 52.0
        else -> 45.0
    }

    private fun breaksPattern(group: RoleGroup, pattern: BaziPattern): Boolean = when {
        ("正官" in pattern.name || "七杀" in pattern.name) && group == RoleGroup.OUTPUT -> true
        "食神" in pattern.name && group == RoleGroup.RESOURCE -> true
        ("正财" in pattern.name || "偏财" in pattern.name) && group == RoleGroup.PEER -> true
        else -> false
    }

    private fun Double.sign2() = "%+.2f".format(this)
    private fun Double.int() = toInt()
    private val ELEMENTS = listOf("木", "火", "土", "金", "水")
    private val RANK_ROLES = listOf("用神", "喜神", "闲神", "偏忌", "忌神")
}
