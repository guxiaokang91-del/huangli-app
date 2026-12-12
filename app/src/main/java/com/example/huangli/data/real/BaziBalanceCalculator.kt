package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrengthResult
import kotlin.math.abs

/**
 * 将旺衰结果换算成“到生扶 50%”的可审计距离。
 * 数值只是当前规则版本中的相对力量，不是现实世界的物理能量。
 */
data class BaziBalanceTarget(
    val element: String,
    val tenGodGroup: String,
    val currentSupportPercent: Int,
    val targetSupportPercent: Int,
    val effectiveAmountToTarget: Double,
    val elementPowerToTarget: Double?,
    val effectPerElementPower: Double,
    val directionText: String,
)

/** 用户可见的属性分：基础命盘 1—100，外加属性可超过 100。 */
data class BaziAttributeScore(
    val baseScore: Int,
    val pointsToFifty: Int,
    val recommendedCardCount: Int,
)

object BaziBalanceCalculator {
    fun toFifty(dayStem: String, element: String, strength: DayMasterStrengthResult): BaziBalanceTarget {
        val dayElement = BaziTenGodEngine.elementOfStem(dayStem)
        val group = BaziTenGodEngine.roleGroupForElement(dayElement, element)
        val effect = BaziRuleConfig.roleEffects.getValue(group)
        val difference = strength.effectiveAdversePower - strength.effectiveSupportPower
        val direction = when {
            abs(difference) < 0.005 -> "已到 50%"
            difference > 0 -> "需增加生扶"
            else -> "需增加克泄耗"
        }
        val elementMovesCorrectly = difference == 0.0 || (difference > 0 && effect > 0) || (difference < 0 && effect < 0)
        val rawPower = if (elementMovesCorrectly && abs(effect) > 0.0) abs(difference) / abs(effect) else null
        return BaziBalanceTarget(
            element = element,
            tenGodGroup = group.displayName,
            currentSupportPercent = strength.supportPercent,
            targetSupportPercent = 50,
            effectiveAmountToTarget = abs(difference),
            elementPowerToTarget = rawPower,
            effectPerElementPower = abs(effect),
            directionText = direction,
        )
    }

    /**
     * 基础分直接取生扶有效占比，因此 50 分就是生扶与克泄耗相等。
     * 属性牌仅给出内部分档建议，不把实物机械折算成命盘分数。
     */
    fun attributeScore(target: BaziBalanceTarget): BaziAttributeScore {
        val base = target.currentSupportPercent.coerceIn(1, 100)
        val gap = (50 - base).coerceAtLeast(0)
        val recommendedCards = when (gap) {
            0 -> 0
            in 1..8 -> 1
            in 9..18 -> 2
            else -> 3
        }
        return BaziAttributeScore(
            baseScore = base,
            pointsToFifty = gap,
            recommendedCardCount = recommendedCards,
        )
    }
}
