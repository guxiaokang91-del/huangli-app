package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.DayMasterStrengthResult
import com.tyme.sixtycycle.SixtyCycle
import kotlin.math.abs
import kotlin.math.roundToInt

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

/** 月令、根气、透干及生扶克泄耗的可解释旺衰计算。 */
internal object BaziStrengthEngine {
    fun calculate(
        cycles: List<SixtyCycle>, dayStem: String,
        branchWeights: List<Double> = BaziRuleConfig.branchPositionWeights,
        stemWeights: Map<Int, Double> = BaziRuleConfig.stemPositionWeights,
        labels: List<String> = listOf("年", "月", "日", "时"),
    ): BaziStrengthCalculation {
        require(cycles.size >= 4 && cycles.size == branchWeights.size && labels.size == cycles.size)
        require(stemWeights.keys.all { it in cycles.indices && it != 2 }) { "日干不计入普通力量" }
        require(branchWeights.all { it > 0.0 } && stemWeights.values.all { it > 0.0 })
        val interaction = BaziInteractionEngine.analyze(cycles, labels.map { "${it}支" })
        val dayElement = BaziTenGodEngine.elementOfStem(dayStem)
        val rolePowers = RoleGroup.entries.associateWith { 0.0 }.toMutableMap()
        val elementPowers = ELEMENTS.associateWith { 0.0 }.toMutableMap()
        val evidence = mutableListOf<String>()

        stemWeights.forEach { (index, positionWeight) ->
            val stem = cycles[index].heavenStem.name
            val god = BaziTenGodEngine.tenGod(dayStem, stem)
            val group = BaziTenGodEngine.roleGroup(god)
            val element = BaziTenGodEngine.elementOfStem(stem)
            rolePowers[group] = rolePowers.getValue(group) + positionWeight
            elementPowers[element] = elementPowers.getValue(element) + positionWeight
            evidence += "${labels[index]}干$stem 为$god，位置权重${positionWeight.format2()}，${effectText(group)}"
        }

        data class Root(val branch: String, val pillar: String, val qi: String, val stem: String, val power: Double)
        val roots = mutableListOf<Root>()
        cycles.forEachIndexed { index, cycle ->
            val branch = cycle.earthBranch.name
            val positionWeight = branchWeights[index]
            val relationFactor = interaction.branchFactors[index]
            BaziRuleConfig.branches.getValue(branch).hidden.forEach { hidden ->
                val qiWeight = BaziRuleConfig.hiddenQiWeights.getValue(hidden.qi)
                val power = positionWeight * qiWeight * relationFactor
                val god = BaziTenGodEngine.tenGod(dayStem, hidden.stem)
                val group = BaziTenGodEngine.roleGroup(god)
                val element = BaziTenGodEngine.elementOfStem(hidden.stem)
                rolePowers[group] = rolePowers.getValue(group) + power
                elementPowers[element] = elementPowers.getValue(element) + power
                if (element == dayElement) roots += Root(branch, "${labels[index]}支", hidden.qi, hidden.stem, power)
                evidence += "${labels[index]}支$branch${hidden.qi}${hidden.stem}为$god：$positionWeight×$qiWeight×${relationFactor.format2()}=${power.format2()}"
            }
        }

        val monthBranch = cycles[1].earthBranch.name
        val monthMainStem = BaziRuleConfig.branches.getValue(monthBranch).hidden.first().stem
        val monthGod = BaziTenGodEngine.tenGod(dayStem, monthMainStem)
        val monthGroup = BaziTenGodEngine.roleGroup(monthGod)
        val monthCommandEffect = BaziRuleConfig.monthCommandEffects.getValue(monthGroup)
        val signedOrdinary = rolePowers.entries.sumOf { (group, power) ->
            power * BaziRuleConfig.roleEffects.getValue(group)
        }
        val ordinaryMagnitude = rolePowers.entries.sumOf { (group, power) ->
            power * abs(BaziRuleConfig.roleEffects.getValue(group))
        }
        val signedTotal = signedOrdinary + monthCommandEffect
        val totalMagnitude = ordinaryMagnitude + abs(monthCommandEffect)
        val weightedIndex = if (totalMagnitude == 0.0) 0.0 else signedTotal / totalMagnitude
        val supportPower = rolePowers.entries.filter { BaziRuleConfig.roleEffects.getValue(it.key) > 0 }.sumOf { (group, power) -> power * BaziRuleConfig.roleEffects.getValue(group) }
        val adversePower = rolePowers.entries.filter { BaziRuleConfig.roleEffects.getValue(it.key) < 0 }.sumOf { (group, power) -> power * abs(BaziRuleConfig.roleEffects.getValue(group)) }
        val effectiveSupportPower = supportPower + monthCommandEffect.coerceAtLeast(0.0)
        val effectiveAdversePower = adversePower + (-monthCommandEffect).coerceAtLeast(0.0)
        val supportPercent = (effectiveSupportPower / (effectiveSupportPower + effectiveAdversePower).coerceAtLeast(0.01) * 100).roundToInt()

        val balancedLower = BaziRuleConfig.strengthThresholds.getValue("中和")
        val balancedUpper = BaziRuleConfig.strengthThresholds.getValue("身偏强")
        val balanceDirection: String
        val balanceEntryAmount: Double
        val balanceCenterAmount: Double
        when {
            weightedIndex < balancedLower -> {
                balanceDirection = "补生扶力"
                balanceEntryAmount = ((balancedLower * totalMagnitude - signedTotal) / (1 - balancedLower)).coerceAtLeast(0.0)
                balanceCenterAmount = (-signedTotal).coerceAtLeast(0.0)
            }
            weightedIndex >= balancedUpper -> {
                balanceDirection = "增加克泄耗"
                balanceEntryAmount = ((signedTotal - balancedUpper * totalMagnitude) / (1 + balancedUpper)).coerceAtLeast(0.0)
                balanceCenterAmount = signedTotal.coerceAtLeast(0.0)
            }
            else -> {
                balanceDirection = "无需单向补偏"
                balanceEntryAmount = 0.0
                balanceCenterAmount = 0.0
            }
        }
        val balanceEntryPercent = (balanceEntryAmount / totalMagnitude.coerceAtLeast(0.01) * 100).roundToInt()

        val level = levelOf(weightedIndex)
        val deLing = monthGroup in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)
        val rootPower = roots.sumOf { it.power }
        val strongRoots = roots.filter { it.power >= BaziRuleConfig.strongRootThreshold }
        val weakRoots = roots.filter { it.power < BaziRuleConfig.strongRootThreshold }
        val deDi = rootPower >= BaziRuleConfig.deDiRootThreshold
        val visibleSupport = stemWeights.entries.sumOf { (index, weight) ->
            val group = BaziTenGodEngine.roleGroup(BaziTenGodEngine.tenGod(dayStem, cycles[index].heavenStem.name))
            if (group in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) weight else 0.0
        }
        val deZhu = visibleSupport >= BaziRuleConfig.deZhuStemThreshold
        val monthCommandText = "$monthBranch 月令以${monthMainStem}${monthGod}司令，${if (deLing) "生扶日主" else effectText(monthGroup)}，月令修正${monthCommandEffect.withSign()}"
        val rootText = if (roots.isEmpty()) {
            "${if (cycles.size == 4) "四支" else "各层地支"}藏干不见${dayElement}根"
        } else {
            roots.joinToString("；") { root ->
                val grade = if (root.power >= BaziRuleConfig.strongRootThreshold) "强根" else "弱根"
                "${root.pillar}${root.branch}${root.qi}${root.stem}$grade（${root.power.format2()}）"
            }
        }
        val summary = buildString {
            append(if (deLing) "得令" else "不得令")
            append("，")
            append(if (deDi) "得地" else "根气不足")
            append("，")
            append(if (deZhu) "得助" else "透干生扶不足")
            append("；加权后${level.displayName}")
        }

        return BaziStrengthCalculation(
            result = DayMasterStrengthResult(
                level = level,
                supportPercent = supportPercent,
                summary = summary,
                weightedIndex = weightedIndex,
                effectiveSupportPower = effectiveSupportPower,
                effectiveAdversePower = effectiveAdversePower,
                balanceDirection = balanceDirection,
                balanceEntryAmount = balanceEntryAmount,
                balanceCenterAmount = balanceCenterAmount,
                balanceEntryPercent = balanceEntryPercent,
                deLing = deLing,
                deDi = deDi,
                deZhu = deZhu,
                hasRoot = roots.isNotEmpty(),
                strongRootCount = strongRoots.size,
                weakRootCount = weakRoots.size,
                monthCommandText = monthCommandText,
                rootText = rootText,
                evidence = listOf(
                    "判定次序：月令 > 根气 > 透干 > 生扶克泄耗 > 合冲刑害",
                    "月令独立修正：${monthCommandEffect.withSign()}；普通力量净值：${signedOrdinary.withSign()}",
                    "含月令后：生扶有效力${effectiveSupportPower.format2()}，克泄耗有效力${effectiveAdversePower.format2()}，旺衰指数${weightedIndex.withSign()}",
                ) + interaction.evidence + evidence,
            ),
            rolePowers = rolePowers,
            elementPowers = elementPowers,
            supportPower = supportPower,
            adversePower = adversePower,
            interaction = interaction,
        )
    }

    private fun levelOf(index: Double): DayMasterStrength {
        val thresholds = BaziRuleConfig.strengthThresholds
        return when {
            index >= thresholds.getValue("身强") -> DayMasterStrength.STRONG
            index >= thresholds.getValue("身偏强") -> DayMasterStrength.SLIGHTLY_STRONG
            index >= thresholds.getValue("中和") -> DayMasterStrength.BALANCED
            index >= thresholds.getValue("身偏弱") -> DayMasterStrength.SLIGHTLY_WEAK
            index >= thresholds.getValue("身弱") -> DayMasterStrength.WEAK
            else -> DayMasterStrength.EXTREMELY_WEAK
        }
    }

    private fun effectText(group: RoleGroup) = when (group) {
        RoleGroup.PEER -> "帮身"
        RoleGroup.RESOURCE -> "生身"
        RoleGroup.OUTPUT -> "泄身"
        RoleGroup.WEALTH -> "耗身"
        RoleGroup.OFFICER -> "克身"
    }

    private fun Double.format2() = "%.2f".format(this)
    private fun Double.withSign() = "%+.2f".format(this)
    private val ELEMENTS = listOf("木", "火", "土", "金", "水")
    private val stemPillarNames = mapOf(0 to "年干", 1 to "月干", 3 to "时干")
    private val branchPillarNames = listOf("年支", "月支", "日支", "时支")
}
