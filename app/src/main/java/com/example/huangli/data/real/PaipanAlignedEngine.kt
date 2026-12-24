package com.example.huangli.data.real

import com.example.huangli.domain.model.BaziPattern
import com.example.huangli.domain.model.BaziUseGodAnalysis
import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.DayMasterStrengthResult
import com.example.huangli.domain.model.ElementUseScore
import com.tyme.sixtycycle.SixtyCycle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt

/**
 * 与排盘 App（03-BaziPaipanApp）完全一致的学术派旺衰与喜用神引擎：
 * 1. 固定分值表：年干 8、月干 12、时干 12；年支 4、月令 40、日支 12、时支 12（藏干 1.0/0.6/0.3）；
 *    大运/流年天干 12、地支 12（大运/流年印星可生助日元）。
 * 2. 先算辰戌丑未四土动态变性与原局相邻天干五合，再计旺衰。
 * 3. 本命局印星仅月令本气计生扶分，其余原局位置不计生扶。
 * 4. 邻位受克降级 + 合冲刑害修正 + 日元自坐比劫保底落偏弱档（>=25分）。
 * 5. 统一 7 级旺衰：0-9 从弱 | 10-24 身弱 | 25-39 身偏弱 | 40-59 均衡 | 60-69 身偏强 | 70-84 身强 | 85-100 从强。
 * 6. 寒热燥湿调候 + 扶抑 + 通关 + 超过 35% 过旺扣分 → 五行逐一模拟排序。
 */
internal object PaipanAlignedEngine {
    private data class HiddenQi(val stem: String, val qi: String, val weight: Double)
    private data class ElementBonus(val element: String, val power: Double, val source: String)
    private data class InteractionOut(
        val branchFactors: List<Double>,
        val stemFactors: List<Double>,
        val branchAdjustmentReasons: List<List<String>>,
        val evidence: List<String>,
        val transformations: List<String>,
        val bonuses: List<ElementBonus>,
    )
    private data class RestraintCounts(val stems: List<Int>, val branches: List<Int>, val evidence: List<String>)
    private data class ClimateOut(
        val climateType: String,
        val primaryGod: List<String>,
        val secondaryGod: List<String>,
        val avoidGod: List<String>,
        val suggestion: String,
    )

    private val ELEMENTS = listOf("金", "木", "水", "火", "土")
    private val NATAL_STEM_POINTS = listOf(8.0, 12.0, 0.0, 12.0)
    private val NATAL_BRANCH_POINTS = listOf(4.0, 40.0, 12.0, 12.0)
    private const val DYNAMIC_STEM_POINT = 12.0
    private const val DYNAMIC_BRANCH_POINT = 12.0

    private val STEM_POSITION_WEIGHTS = listOf(0.90, 1.20, 0.00, 1.00)
    private val BRANCH_POSITION_WEIGHTS = listOf(0.90, 2.00, 1.30, 1.00)
    private val ROLE_EFFECTS = mapOf(
        RoleGroup.PEER to 1.00,
        RoleGroup.RESOURCE to 0.85,
        RoleGroup.OUTPUT to 0.75,
        RoleGroup.WEALTH to 0.85,
        RoleGroup.OFFICER to 1.00,
    )
    private val GENERATES = mapOf("木" to "火", "火" to "土", "土" to "金", "金" to "水", "水" to "木")
    private val CONTROLS = mapOf("木" to "土", "土" to "水", "水" to "火", "火" to "金", "金" to "木")
    private val STEM_ELEMENTS = mapOf(
        "甲" to "木", "乙" to "木", "丙" to "火", "丁" to "火", "戊" to "土",
        "己" to "土", "庚" to "金", "辛" to "金", "壬" to "水", "癸" to "水",
    )
    private val BRANCH_ELEMENTS = mapOf(
        "子" to "水", "丑" to "土", "寅" to "木", "卯" to "木",
        "辰" to "土", "巳" to "火", "午" to "火", "未" to "土",
        "申" to "金", "酉" to "金", "戌" to "土", "亥" to "水",
    )
    private fun hidden(vararg values: String): List<HiddenQi> {
        val qis = listOf("本气", "中气", "余气")
        val weights = listOf(1.0, 0.6, 0.3)
        return values.mapIndexed { idx, stem -> HiddenQi(stem, qis[idx], weights[idx]) }
    }
    private val HIDDEN_STEMS = linkedMapOf(
        "子" to hidden("癸"), "丑" to hidden("己", "癸", "辛"),
        "寅" to hidden("甲", "丙", "戊"), "卯" to hidden("乙"),
        "辰" to hidden("戊", "乙", "癸"), "巳" to hidden("丙", "戊", "庚"),
        "午" to hidden("丁", "己"), "未" to hidden("己", "丁", "乙"),
        "申" to hidden("庚", "壬", "戊"), "酉" to hidden("辛"),
        "戌" to hidden("戊", "辛", "丁"), "亥" to hidden("壬", "甲"),
    )
    private fun season(metal: Double, wood: Double, water: Double, fire: Double, earth: Double) =
        mapOf("金" to metal, "木" to wood, "水" to water, "火" to fire, "土" to earth)
    private val SEASON_WEIGHTS = mapOf(
        "寅" to season(0.716, 1.571, 0.862, 1.548, 0.924),
        "卯" to season(0.707, 2.000, 1.000, 1.414, 0.500),
        "辰" to season(1.161, 1.166, 0.800, 1.074, 1.421),
        "巳" to season(0.924, 0.862, 0.716, 1.571, 1.548),
        "午" to season(0.774, 0.912, 0.645, 1.700, 1.590),
        "未" to season(1.069, 0.924, 0.612, 1.341, 1.674),
        "申" to season(1.641, 0.795, 1.498, 0.674, 1.012),
        "酉" to season(2.000, 0.500, 1.414, 0.707, 1.000),
        "戌" to season(1.498, 0.674, 0.795, 1.012, 1.641),
        "亥" to season(0.912, 1.590, 1.700, 0.774, 0.645),
        "子" to season(1.000, 1.414, 2.000, 0.500, 0.707),
        "丑" to season(1.348, 0.898, 1.041, 0.821, 1.512),
    )
    private val CLASHES = setOf("子午", "卯酉", "寅申", "巳亥", "辰戌", "丑未")
    private val HARMS = setOf("子未", "丑午", "寅巳", "卯辰", "申亥", "酉戌")
    private val BREAKS = setOf("子酉", "寅亥", "卯午", "辰丑", "巳申", "未戌")
    private val PAIR_PUNISHMENTS = setOf("子卯")
    private val SELF_PUNISHMENTS = setOf("辰", "午", "酉", "亥")
    private val TRIPLE_PUNISHMENTS = listOf(setOf("丑", "未", "戌"), setOf("寅", "巳", "申"))
    private val SIX_COMBINATIONS = linkedMapOf(
        "子丑" to "土", "寅亥" to "木", "卯戌" to "火",
        "辰酉" to "金", "巳申" to "水", "午未" to "土",
    )
    private val THREE_COMBINATIONS = linkedMapOf("申子辰" to "水", "寅午戌" to "火", "亥卯未" to "木", "巳酉丑" to "金")
    private val THREE_MEETINGS = linkedMapOf("亥子丑" to "水", "寅卯辰" to "木", "巳午未" to "火", "申酉戌" to "金")
    private val STEM_COMBINATIONS = linkedMapOf("甲己" to "土", "乙庚" to "金", "丙辛" to "水", "丁壬" to "木", "戊癸" to "火")
    private val STEM_CLASHES = setOf("甲庚", "乙辛", "丙壬", "丁癸")
    private val RANK_ROLES = listOf("用神", "喜神", "闲神", "偏忌", "忌神")

    fun calculateStrength(cycles: List<SixtyCycle>, dayStem: String, labels: List<String>): BaziStrengthCalculation {
        require(cycles.size >= 4)
        val natal = cycles.take(4)
        val dynamic = cycles.drop(4)
        val dayElement = STEM_ELEMENTS.getValue(dayStem)
        val monthBranch = natal[1].earthBranch.name
        val season = SEASON_WEIGHTS[monthBranch] ?: ELEMENTS.associateWith { 1.0 }
        val interactions = analyzeInteractions(natal, season)
        val restraintCounts = restraintCounts(natal)

        // 1. 辰戌丑未四土动态变性
        val earthNotes = mutableListOf<String>()
        val effectiveBranchElements = cycles.mapIndexed { idx, _ ->
            val scope = if (idx < 4) listOf("年支", "月支", "日支", "时支")[idx] else "${labels.getOrElse(idx) { "岁运" }}支"
            resolveFourEarthElement(idx, cycles, scope, earthNotes)
        }

        // 2. 原局相邻天干五合（日元不轻易变性）
        val stemTransformNotes = mutableListOf<String>()
        val effectiveStemElements = natal.map { STEM_ELEMENTS.getValue(it.heavenStem.name) }.toMutableList()
        val monthEffectiveEl = effectiveBranchElements[1]
        for (i in 0..2) {
            val pairTarget = pairValue(natal[i].heavenStem.name, natal[i + 1].heavenStem.name, STEM_COMBINATIONS) ?: continue
            val hasRoot = effectiveBranchElements[i] == pairTarget || effectiveBranchElements[i + 1] == pairTarget
            val monthHelps = monthEffectiveEl == pairTarget || GENERATES[monthEffectiveEl] == pairTarget
            if (hasRoot || monthHelps) {
                val stemLabels = listOf("年干", "月干", "日干", "时干")
                if (i != 2) effectiveStemElements[i] = pairTarget
                if (i + 1 != 2) effectiveStemElements[i + 1] = pairTarget
                stemTransformNotes += "${stemLabels[i]}${natal[i].heavenStem.name}与${stemLabels[i + 1]}${natal[i + 1].heavenStem.name}紧邻合化$pairTarget 成功（先合化再算强弱）"
            }
        }

        val elementPower = ELEMENTS.associateWith { 0.0 }.toMutableMap()
        val rolePowers = RoleGroup.entries.associateWith { 0.0 }.toMutableMap()
        var supportPoints = 0.0
        var pressurePoints = 0.0
        var strongRootCount = 0
        var weakRootCount = 0
        val rootTexts = mutableListOf<String>()

        val stemNames = listOf("年干", "月干", "日干", "时干")
        natal.forEachIndexed { index, cycle ->
            if (index == 2) return@forEachIndexed
            val element = effectiveStemElements[index]
            val basePt = NATAL_STEM_POINTS[index]
            val relation = roleGroupByElement(dayElement, element)
            val rFactor = if (relation in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) restraintFactor(restraintCounts.stems[index], false) else 1.0
            val iFactor = interactions.stemFactors[index]
            val rawPower = basePt * rFactor * iFactor

            elementPower[element] = elementPower.getValue(element) + rawPower
            rolePowers[relation] = rolePowers.getValue(relation) + rawPower
            when (relation) {
                RoleGroup.PEER -> supportPoints += rawPower
                RoleGroup.RESOURCE -> Unit // 学术派：原局天干印星不计生扶分
                else -> pressurePoints += rawPower
            }
        }

        val branchNames = listOf("年支", "月支", "日支", "时支")
        natal.forEachIndexed { index, cycle ->
            val branch = cycle.earthBranch.name
            val basePt = NATAL_BRANCH_POINTS[index]
            val isMonth = index == 1
            val iFactor = interactions.branchFactors[index]
            val hiddenList = HIDDEN_STEMS.getValue(branch)
            val transformedBranchEl = effectiveBranchElements[index]
            val defaultBranchEl = BRANCH_ELEMENTS.getValue(branch)
            val earthTransformed = transformedBranchEl != defaultBranchEl

            hiddenList.forEachIndexed { hIdx, hidden ->
                val isMain = hIdx == 0
                val element = if (isMain) transformedBranchEl else STEM_ELEMENTS.getValue(hidden.stem)
                if (!isMain && earthTransformed && element == transformedBranchEl) return@forEachIndexed
                val relation = roleGroupByElement(dayElement, element)
                val rFactor = if (relation in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) {
                    restraintFactor(restraintCounts.branches[index], isMonth)
                } else 1.0
                val rawPower = basePt * hidden.weight * rFactor * iFactor

                elementPower[element] = elementPower.getValue(element) + rawPower
                rolePowers[relation] = rolePowers.getValue(relation) + rawPower

                when (relation) {
                    RoleGroup.PEER -> supportPoints += rawPower
                    RoleGroup.RESOURCE -> if (isMonth && isMain) supportPoints += rawPower
                    else -> pressurePoints += rawPower
                }

                if (element == dayElement) {
                    val combinedFactor = iFactor * rFactor
                    val grade = rootGrade(hidden.qi, restraintCounts.branches[index])
                    if (grade == "强根" && combinedFactor >= 0.60) strongRootCount++ else weakRootCount++
                    rootTexts += "${branchNames[index]}$branch 藏${hidden.stem}为$grade（保留${(combinedFactor * 100).roundToInt()}%）"
                }
            }
        }

        // 3. 叠加大运 / 流年（大运流年印枭可生助日元）
        dynamic.forEachIndexed { dIdx, cycle ->
            val stemEl = STEM_ELEMENTS.getValue(cycle.heavenStem.name)
            val stemRel = roleGroupByElement(dayElement, stemEl)
            elementPower[stemEl] = elementPower.getValue(stemEl) + DYNAMIC_STEM_POINT
            rolePowers[stemRel] = rolePowers.getValue(stemRel) + DYNAMIC_STEM_POINT
            if (stemRel in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) supportPoints += DYNAMIC_STEM_POINT
            else pressurePoints += DYNAMIC_STEM_POINT

            val branch = cycle.earthBranch.name
            val transformedBranchEl = effectiveBranchElements[4 + dIdx]
            val dEarthTransformed = transformedBranchEl != BRANCH_ELEMENTS.getValue(branch)
            HIDDEN_STEMS.getValue(branch).forEachIndexed { hIdx, hidden ->
                val el = if (hIdx == 0) transformedBranchEl else STEM_ELEMENTS.getValue(hidden.stem)
                if (hIdx > 0 && dEarthTransformed && el == transformedBranchEl) return@forEachIndexed
                val rel = roleGroupByElement(dayElement, el)
                val pt = DYNAMIC_BRANCH_POINT * hidden.weight
                elementPower[el] = elementPower.getValue(el) + pt
                rolePowers[rel] = rolePowers.getValue(rel) + pt
                if (rel in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) supportPoints += pt
                else pressurePoints += pt
            }
        }

        // 4. 原局合化成立加成
        for (bonus in interactions.bonuses) {
            val rel = roleGroupByElement(dayElement, bonus.element)
            val scaledBonus = bonus.power * 20.0
            elementPower[bonus.element] = elementPower.getValue(bonus.element) + scaledBonus
            rolePowers[rel] = rolePowers.getValue(rel) + scaledBonus
            if (rel == RoleGroup.PEER || (rel == RoleGroup.RESOURCE && dynamic.isNotEmpty())) {
                supportPoints += scaledBonus
            } else if (rel !in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) {
                pressurePoints += scaledBonus
            }
        }

        val rawDirectScore = supportPoints.coerceIn(0.0, 100.0)
        var adjustedScore = rawDirectScore
        val monthRelation = roleGroupByElement(dayElement, effectiveBranchElements[1])
        val deLing = monthRelation in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)
        val deDi = (strongRootCount + weakRootCount) > 0
        val helpingStems = listOf(0, 1, 3).mapNotNull { idx ->
            val role = roleGroupByElement(dayElement, effectiveStemElements[idx])
            if (role == RoleGroup.PEER) stemNames[idx] + natal[idx].heavenStem.name + role.displayName else null
        }
        val deZhu = helpingStems.isNotEmpty()

        // 日元自坐比劫且未被多次克制，保底落偏弱档（25分）
        val dayMainRelation = roleGroupByElement(dayElement, effectiveBranchElements[2])
        if (dayMainRelation == RoleGroup.PEER && restraintCounts.branches[2] <= 1 && adjustedScore < 25.0) {
            adjustedScore = 25.0
        }

        val score = adjustedScore.roundToInt().coerceIn(0, 100)
        val level = levelForScore(score)
        val weightedIndex = ((score - 50.0) / 50.0).coerceIn(-1.0, 1.0)
        val balanceDirection = when {
            score >= 85 -> "顺势从强（喜印比）"
            score < 10 -> "顺势从弱（喜克泄耗）"
            score < 40 -> "补生扶力"
            score >= 60 -> "增加克泄耗"
            else -> "命局均衡，随调候取用"
        }
        val balanceEntryAmount = when {
            score in 10..39 -> (40 - score).toDouble()
            score in 60..84 -> (score - 59).toDouble()
            else -> 0.0
        }
        val balanceCenterAmount = abs(score - 50).toDouble()
        val monthCommandText = "月支$monthBranch（有效五行${effectiveBranchElements[1]}，${monthRelation.displayName}，${if (deLing) "得令" else "不得令"}）"
        val rootText = rootTexts.ifEmpty { listOf("无强根") }.joinToString("；")
        val evidence = buildList {
            add("日主：$dayStem$dayElement；$monthCommandText")
            if (earthNotes.isNotEmpty()) add("四土变性：${earthNotes.joinToString("；")}")
            if (stemTransformNotes.isNotEmpty()) add("天干合化：${stemTransformNotes.joinToString("；")}")
            add("根气：$rootText")
            add("得助：" + helpingStems.ifEmpty { listOf("无") }.joinToString("；"))
            add("生扶总分：${f1(supportPoints)}分；克泄耗总分：${f1(pressurePoints)}分；综合${score}分（${level.displayName}）")
        }

        val summary = "${level.displayName}，${if (deLing) "得令" else "不得令"}、${if (deDi) "得地" else "不得地"}、${if (deZhu) "得助" else "不得助"}，$balanceDirection"

        val result = DayMasterStrengthResult(
            level = level,
            supportPercent = score,
            summary = summary,
            weightedIndex = weightedIndex,
            effectiveSupportPower = round4(supportPoints),
            effectiveAdversePower = round4(pressurePoints),
            balanceDirection = balanceDirection,
            balanceEntryAmount = balanceEntryAmount,
            balanceCenterAmount = balanceCenterAmount,
            balanceEntryPercent = balanceEntryAmount.roundToInt(),
            deLing = deLing,
            deDi = deDi,
            deZhu = deZhu,
            hasRoot = deDi,
            strongRootCount = strongRootCount,
            weakRootCount = weakRootCount,
            monthCommandText = monthCommandText,
            rootText = rootText,
            evidence = evidence,
        )

        val compatInteraction = BaziInteractionResult(
            branchFactors = interactions.branchFactors + List(dynamic.size) { 1.0 },
            evidence = interactions.evidence,
            transformationEvidence = stemTransformNotes + interactions.transformations,
        )

        return BaziStrengthCalculation(
            result = result,
            rolePowers = rolePowers,
            elementPowers = elementPower,
            supportPower = round4(supportPoints),
            adversePower = round4(pressurePoints),
            interaction = compatInteraction,
        )
    }

    fun analyzeUseGod(
        cycles: List<SixtyCycle>,
        dayStem: String,
        pattern: BaziPattern,
        strength: BaziStrengthCalculation,
    ): BaziUseGodAnalysis {
        val natal = cycles.take(4)
        val score = strength.result.supportPercent
        val dayElement = STEM_ELEMENTS.getValue(dayStem)
        val resource = producerOf(dayElement)
        val output = GENERATES.getValue(dayElement)
        val wealth = CONTROLS.getValue(dayElement)
        val officer = controllerOf(dayElement)

        val followStrong = score >= 85
        val followWeak = score < 10
        val needsSupport = (score in 10..39) || followStrong
        val balanced = score in 40..59
        val climate = analyzeClimate(natal)

        val dominantPressure = strength.rolePowers
            .filterKeys { it !in setOf(RoleGroup.PEER, RoleGroup.RESOURCE) }
            .maxByOrNull { it.value }?.key

        val fuyi = when {
            followStrong -> if ((strength.rolePowers[RoleGroup.RESOURCE] ?: 0.0) >= (strength.rolePowers[RoleGroup.PEER] ?: 0.0)) dayElement else resource
            followWeak -> when (dominantPressure) {
                RoleGroup.WEALTH -> output
                else -> wealth
            }
            balanced -> wealth
            !needsSupport -> when (strength.rolePowers.maxByOrNull { it.value }?.key) {
                RoleGroup.RESOURCE -> wealth
                else -> output
            }
            else -> when (dominantPressure) {
                RoleGroup.OFFICER, RoleGroup.OUTPUT -> resource
                RoleGroup.WEALTH -> dayElement
                else -> resource
            }
        }
        val fuyiJoy = when {
            followStrong -> if (fuyi == dayElement) resource else dayElement
            followWeak -> if (fuyi == wealth) output else wealth
            balanced -> output
            needsSupport -> dayElement
            else -> wealth
        }
        val bridge = when {
            followStrong -> dayElement
            followWeak -> officer
            dominantPressure in setOf(RoleGroup.OFFICER, RoleGroup.OUTPUT) && needsSupport -> resource
            else -> fuyi
        }

        val total = strength.elementPowers.values.sum().coerceAtLeast(0.0001)
        val baseRatio = (score / 100.0).coerceIn(0.0, 1.0)
        val simulated = ELEMENTS.map { candidate ->
            val group = roleGroupByElement(dayElement, candidate)
            val effect = ROLE_EFFECTS.getValue(group)
            val balanceGain = when {
                followStrong -> if (group in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) 35.0 else if (group == RoleGroup.OFFICER) -40.0 else -15.0
                followWeak -> if (group !in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) 35.0 else -35.0
                else -> {
                    val oldDistance = abs(baseRatio - 0.5)
                    val newSupport = strength.supportPower + if (group in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) effect * 12.0 else 0.0
                    val newPressure = strength.adversePower + if (group !in setOf(RoleGroup.PEER, RoleGroup.RESOURCE)) effect * 12.0 else 0.0
                    val newRatio = if (newSupport + newPressure > 0) newSupport / (newSupport + newPressure) else 0.5
                    ((oldDistance - abs(newRatio - 0.5)) * 200.0).coerceIn(-50.0, 50.0)
                }
            }
            val climateGain = when (candidate) {
                in climate.primaryGod -> 30.0
                in climate.secondaryGod -> 16.0
                in climate.avoidGod -> -24.0
                else -> 0.0
            }
            val patternGain = when (candidate) {
                fuyi -> 28.0
                fuyiJoy -> 15.0
                bridge -> 12.0
                else -> 0.0
            }
            val flowGain = when {
                GENERATES[candidate] == dayElement -> 12.0
                GENERATES[candidate] == fuyi -> 8.0
                else -> 0.0
            }
            val share = (strength.elementPowers[candidate] ?: 0.0) / total
            val penalties = mutableListOf<String>()
            val excessPenalty = if (!followStrong && !followWeak && share > 0.35) {
                penalties += "${candidate}占比${(share * 100).roundToInt()}%偏旺，过旺扣分 -20"
                20.0
            } else 0.0
            val rawScore = (balanceGain * 0.45 + climateGain * 0.25 + flowGain * 0.15 + patternGain * 0.15 - excessPenalty).roundToInt()
            ElementUseScore(
                element = candidate,
                score = (rawScore + 50).coerceIn(0, 100).toDouble(),
                role = "",
                fuyiScore = (balanceGain + 50.0).coerceIn(0.0, 100.0),
                tiaohouScore = (climateGain + 50.0).coerceIn(0.0, 100.0),
                tongguanScore = (flowGain + 50.0).coerceIn(0.0, 100.0),
                patternScore = (patternGain + 50.0).coerceIn(0.0, 100.0),
                penalties = penalties,
                explanation = "${candidate}为${group.displayName}；排盘综合模拟得分 ${if (rawScore >= 0) "+" else ""}$rawScore（调候：${climate.climateType}）",
            )
        }.sortedByDescending { it.score }
            .mapIndexed { idx, item -> item.copy(role = RANK_ROLES[idx]) }

        val followLabel = when {
            followStrong -> "从强（强极变弱，喜印枭比劫）"
            followWeak && !strength.result.deLing && !strength.result.deZhu && strength.result.strongRootCount == 0 ->
                "从弱（弱极变强，喜克泄耗）"
            else -> "否（常规格局，按7档旺衰取用）"
        }
        val fuyiReason = when {
            followStrong -> "从强格（85分以上）：喜用反转为印枭、比劫，最忌官杀破格"
            followWeak -> "从弱格（不足10分）：喜用反转为财才、食伤、官杀，忌比劫印星破格"
            balanced -> "命局均衡（40-59分）：以财星、食伤与调候为主"
            needsSupport -> "身弱/偏弱：先化解${dominantPressure?.displayName ?: "克泄耗"}，再取印比生扶"
            else -> "身强/偏强：取食伤、财才、官杀泄耗克"
        }
        val climatePrimary = climate.primaryGod.firstOrNull() ?: "平衡"
        val climateSecondary = climate.secondaryGod.firstOrNull() ?: "—"
        val climateThird = climate.avoidGod.joinToString("、").ifBlank { "—" }

        return BaziUseGodAnalysis(
            followPattern = followLabel,
            followEvidence = listOf("综合生扶分 ${score} 分，格局：${pattern.name}"),
            fuyiUseGod = fuyi,
            fuyiJoyGod = fuyiJoy,
            fuyiReason = fuyiReason,
            tiaohouPrimary = climatePrimary,
            tiaohouSecondary = climateSecondary,
            tiaohouThird = "忌$climateThird",
            tiaohouStatus = climate.climateType,
            tiaohouReason = climate.suggestion,
            tongguanUseGod = bridge,
            tongguanReason = "以${bridge}疏通命局气势并衔接喜用",
            comprehensiveUseGod = simulated[0].element,
            comprehensiveJoyGod = simulated[1].element,
            ranking = simulated,
            interactionEvidence = strength.interaction.evidence,
            transformationEvidence = strength.interaction.transformationEvidence,
        )
    }

    private fun analyzeClimate(pillars: List<SixtyCycle>): ClimateOut {
        var hot = 0.0
        var cold = 0.0
        var dry = 0.0
        var wet = 0.0
        fun add(char: String, weight: Double) {
            when (char) {
                "丙", "丁", "巳", "午" -> { hot += 3 * weight; dry += 3 * weight }
                "壬", "癸", "亥", "子" -> { cold += 3 * weight; wet += 3 * weight }
                "丑", "辰" -> { wet += 2 * weight; cold += weight }
                "未", "戌" -> { dry += 2 * weight; hot += weight }
                "甲", "乙", "寅", "卯" -> { wet += weight; hot += 0.5 * weight }
                "庚", "辛", "申", "酉" -> { cold += weight; wet += 0.5 * weight; dry += 0.5 * weight }
            }
        }
        pillars.forEach {
            add(it.heavenStem.name, 1.0)
            add(it.earthBranch.name, 1.0)
            HIDDEN_STEMS.getValue(it.earthBranch.name).forEach { h -> add(h.stem, 0.45) }
        }
        when (pillars[1].earthBranch.name) {
            in setOf("寅", "卯", "辰") -> { wet += 5; hot += 1 }
            in setOf("巳", "午", "未") -> { hot += 8; dry += 7 }
            in setOf("申", "酉", "戌") -> { dry += 6; cold += 2 }
            else -> { cold += 8; wet += 7 }
        }
        val hotColdDiff = hot - cold
        val dryWetDiff = dry - wet
        val isHot = hotColdDiff >= 6
        val isCold = hotColdDiff <= -6
        val isDry = dryWetDiff >= 6
        val isWet = dryWetDiff <= -6
        return when {
            isHot && isDry -> ClimateOut("燥热", listOf("水"), listOf("金"), listOf("火", "土"), "命局燥热之气较重，调候宜水润局，金水相生为佳。")
            isCold && isWet -> ClimateOut("寒湿", listOf("火"), listOf("土"), listOf("水"), "命局寒湿之气较重，调候宜火暖局，燥土制湿。")
            isHot && isWet -> ClimateOut("湿热", listOf("金"), listOf("水", "土"), listOf("火"), "命局湿热并见，宜先化湿再清热，金水并用为佳。")
            isCold && isDry -> ClimateOut("寒燥", listOf("火"), listOf("木", "水"), listOf("金"), "命局寒燥并见，宜火暖局，同时适度用水木滋润。")
            else -> ClimateOut("气候平和", listOf("平衡"), listOf("随格局"), emptyList(), "寒热燥湿相对平衡，重点看旺衰与喜用神。")
        }
    }

    private fun resolveFourEarthElement(
        index: Int,
        allPillars: List<SixtyCycle>,
        scope: String,
        notes: MutableList<String>,
    ): String {
        val branch = allPillars[index].earthBranch.name
        val defaultEl = BRANCH_ELEMENTS.getValue(branch)
        if (branch !in setOf("辰", "丑", "未", "戌")) return defaultEl

        val allBranches = allPillars.map { it.earthBranch.name }.toSet()
        val adjacentBranches = buildSet {
            if (index >= 4) {
                addAll(allBranches)
            } else {
                allPillars.getOrNull(index - 1)?.let { add(it.earthBranch.name) }
                allPillars.getOrNull(index + 1)?.let { add(it.earthBranch.name) }
                for (d in 4 until allPillars.size) add(allPillars[d].earthBranch.name)
            }
        }
        val allStems = allPillars.map { STEM_ELEMENTS.getValue(it.heavenStem.name) }
        val monthBaseEl = BRANCH_ELEMENTS.getValue(allPillars[1].earthBranch.name)
        fun hasLead(el: String) = el in allStems || monthBaseEl == el || GENERATES[monthBaseEl] == el

        val sameStemEl = STEM_ELEMENTS.getValue(allPillars[index].heavenStem.name)
        val neighbors = buildList {
            add(sameStemEl)
            allPillars.getOrNull(index - 1)?.let { add(STEM_ELEMENTS.getValue(it.heavenStem.name)); add(BRANCH_ELEMENTS.getValue(it.earthBranch.name)) }
            allPillars.getOrNull(index + 1)?.let { add(STEM_ELEMENTS.getValue(it.heavenStem.name)); add(BRANCH_ELEMENTS.getValue(it.earthBranch.name)) }
        }
        val waterCnt = neighbors.count { it == "水" }
        val fireCnt = neighbors.count { it == "火" }

        val resolved = when (branch) {
            "辰" -> when {
                "寅" in allBranches && "卯" in allBranches && hasLead("木") -> "木"
                (("申" in allBranches && "子" in allBranches) || "申" in adjacentBranches || "子" in adjacentBranches) && hasLead("水") -> "水"
                "酉" in adjacentBranches && hasLead("金") -> "金"
                "戌" in allBranches -> "土"
                sameStemEl == "水" || (waterCnt >= 2 && waterCnt > fireCnt) -> "水"
                else -> "土"
            }
            "丑" -> when {
                "亥" in allBranches && "子" in allBranches && hasLead("水") -> "水"
                (("巳" in allBranches && "酉" in allBranches) || "巳" in adjacentBranches || "酉" in adjacentBranches) && hasLead("金") -> "金"
                "未" in allBranches || "子" in adjacentBranches -> "土"
                sameStemEl == "水" || (waterCnt >= 2 && waterCnt > fireCnt) -> "水"
                else -> "土"
            }
            "未" -> when {
                "巳" in allBranches && "午" in allBranches && hasLead("火") -> "火"
                (("亥" in allBranches && "卯" in allBranches) || "亥" in adjacentBranches || "卯" in adjacentBranches) && hasLead("木") -> "木"
                "丑" in allBranches -> "土"
                sameStemEl == "火" || (fireCnt >= 2 && fireCnt > waterCnt) -> "火"
                else -> "土"
            }
            "戌" -> when {
                "申" in allBranches && "酉" in allBranches && hasLead("金") -> "金"
                (("寅" in allBranches && "午" in allBranches) || "寅" in adjacentBranches || "午" in adjacentBranches || "卯" in adjacentBranches) && hasLead("火") -> "火"
                "辰" in allBranches -> "土"
                sameStemEl == "火" || (fireCnt >= 2 && fireCnt > waterCnt) -> "火"
                else -> "土"
            }
            else -> defaultEl
        }
        if (resolved != defaultEl) notes += "$scope$branch 变性为$resolved"
        return resolved
    }

    private fun analyzeInteractions(pillars: List<SixtyCycle>, season: Map<String, Double>): InteractionOut {
        val labels = listOf("年", "月", "日", "时")
        val branches = pillars.map { it.earthBranch.name }
        val stems = pillars.map { it.heavenStem.name }
        val branchFactors = MutableList(4) { 1.0 }
        val stemFactors = MutableList(4) { 1.0 }
        val branchReasons = List(4) { mutableListOf<String>() }
        val clashHits = MutableList(4) { 0 }
        val evidence = mutableListOf<String>()
        val transformations = mutableListOf<String>()
        val bonuses = mutableListOf<ElementBonus>()

        for (l in 0..2) for (r in l + 1..3) {
            val a = branches[l]
            val b = branches[r]
            if (pairMatches(a, b, CLASHES)) {
                clashHits[l]++
                clashHits[r]++
                evidence += "${labels[l]}支$a 与${labels[r]}支$b 相冲，相关根气降低但不删除"
            }
            applyPair(a, b, HARMS, 0.90, "相害", l, r, labels, branchFactors, evidence)
            applyPair(a, b, BREAKS, 0.90, "相破", l, r, labels, branchFactors, evidence)
            applyPair(a, b, PAIR_PUNISHMENTS, 0.85, "相刑", l, r, labels, branchFactors, evidence)
        }
        clashHits.forEachIndexed { idx, hits ->
            if (hits > 0) branchFactors[idx] *= if (hits > 1) 0.60 else 0.75
        }
        for (br in SELF_PUNISHMENTS) {
            val idxs = branches.indices.filter { branches[it] == br }
            if (idxs.size >= 2) {
                idxs.forEach { branchFactors[it] *= 0.85 }
                evidence += "$br$br 自刑，相关力量保留85%"
            }
        }
        for (group in TRIPLE_PUNISHMENTS) {
            val idxs = groupIndices(branches, group.toList())
            if (idxs.size == group.size) {
                idxs.forEach { branchFactors[it] *= 0.85 }
                evidence += "${group.joinToString("")}三刑，相关力量保留85%"
            }
        }

        processCombinations("三会", THREE_MEETINGS, pillars, season, clashHits, branchFactors, transformations, bonuses)
        processCombinations("三合", THREE_COMBINATIONS, pillars, season, clashHits, branchFactors, transformations, bonuses)
        processCombinations("六合", SIX_COMBINATIONS, pillars, season, clashHits, branchFactors, transformations, bonuses)

        for (l in 0..2) for (r in l + 1..3) {
            val a = stems[l]
            val b = stems[r]
            if (pairMatches(a, b, STEM_CLASHES)) {
                stemFactors[l] *= 0.90
                stemFactors[r] *= 0.90
                evidence += "${labels[l]}干$a 与${labels[r]}干$b 相冲，双方力量保留90%"
            }
            val transform = pairValue(a, b, STEM_COMBINATIONS) ?: continue
            val source = "$a$b 天干合"
            if (canTransform(transform, branches.indices.toList(), pillars, season, clashHits)) {
                val sum = STEM_POSITION_WEIGHTS[l] + STEM_POSITION_WEIGHTS[r]
                bonuses += ElementBonus(transform, season.getValue(transform) * sum * 0.02, source)
                transformations += "$source 化$transform 成立（得令/得势、有根、透干、无冲）"
            } else {
                stemFactors[l] *= 0.95
                stemFactors[r] *= 0.95
                transformations += "$source 只论合不论化，双方力量保留95%"
            }
        }

        return InteractionOut(
            branchFactors.map { round4(max(0.35, it)) },
            stemFactors.map { round4(max(0.50, it)) },
            branchReasons,
            evidence.ifEmpty { listOf("四柱未见直接冲、刑、害、破") },
            transformations.ifEmpty { listOf("命局未成六合、三合、三会或天干合化") },
            bonuses,
        )
    }

    private fun applyPair(
        a: String, b: String, rules: Set<String>, factor: Double, name: String,
        l: Int, r: Int, labels: List<String>, branchFactors: MutableList<Double>, evidence: MutableList<String>,
    ) {
        if (!pairMatches(a, b, rules)) return
        branchFactors[l] *= factor
        branchFactors[r] *= factor
        evidence += "${labels[l]}支$a 与${labels[r]}支$b$name，双方力量保留${(factor * 100).roundToInt()}%"
    }

    private fun processCombinations(
        kind: String, rules: Map<String, String>, pillars: List<SixtyCycle>,
        season: Map<String, Double>, clashHits: List<Int>,
        branchFactors: MutableList<Double>, transformations: MutableList<String>, bonuses: MutableList<ElementBonus>,
    ) {
        val branches = pillars.map { it.earthBranch.name }
        for ((groupText, transformEl) in rules) {
            val idxs = groupIndices(branches, groupText.map(Char::toString))
            if (idxs.size != groupText.length) continue
            if (canTransform(transformEl, idxs, pillars, season, clashHits)) {
                val positionSum = idxs.sumOf { BRANCH_POSITION_WEIGHTS[it] }
                bonuses += ElementBonus(transformEl, season.getValue(transformEl) * positionSum * 0.02, "$groupText$kind")
                transformations += "$groupText$kind 化$transformEl 成立（得令/得势、有根、透干、无冲）"
            } else {
                idxs.forEach { branchFactors[it] *= 0.95 }
                transformations += "$groupText$kind 只论合不论化，相关力量保留95%"
            }
        }
    }

    private fun canTransform(
        element: String, indices: List<Int>, pillars: List<SixtyCycle>,
        season: Map<String, Double>, clashHits: List<Int>,
    ): Boolean {
        val monthMain = HIDDEN_STEMS.getValue(pillars[1].earthBranch.name).first().stem
        val monthSupports = STEM_ELEMENTS.getValue(monthMain) == element || season.getValue(element) >= 1.40
        val hasRoot = pillars.any { STEM_ELEMENTS.getValue(HIDDEN_STEMS.getValue(it.earthBranch.name).first().stem) == element }
        val transparent = pillars.any { STEM_ELEMENTS.getValue(it.heavenStem.name) == element }
        val broken = indices.any { clashHits[it] > 0 }
        return monthSupports && hasRoot && transparent && !broken
    }

    private fun restraintCounts(pillars: List<SixtyCycle>): RestraintCounts {
        fun elem(ch: String) = STEM_ELEMENTS[ch] ?: BRANCH_ELEMENTS[ch].orEmpty()
        fun controlled(target: String, source: String) = CONTROLS[elem(source)] == elem(target)
        fun count(target: String, sources: List<String>) = sources.count { controlled(target, it) }
        val stemSources = listOf(
            listOf(pillars[0].earthBranch.name, pillars[1].heavenStem.name, pillars[1].earthBranch.name),
            listOf(pillars[0].heavenStem.name, pillars[0].earthBranch.name, pillars[1].earthBranch.name, pillars[2].earthBranch.name),
            emptyList(),
            listOf(pillars[2].earthBranch.name, pillars[3].earthBranch.name),
        )
        val branchSources = listOf(
            listOf(pillars[0].heavenStem.name, pillars[1].heavenStem.name, pillars[1].earthBranch.name),
            listOf(pillars[0].heavenStem.name, pillars[0].earthBranch.name, pillars[1].heavenStem.name, pillars[2].earthBranch.name),
            listOf(pillars[3].heavenStem.name, pillars[3].earthBranch.name, pillars[1].heavenStem.name, pillars[1].earthBranch.name),
            listOf(pillars[3].heavenStem.name, pillars[2].earthBranch.name),
        )
        return RestraintCounts(
            pillars.indices.map { count(pillars[it].heavenStem.name, stemSources[it]) },
            pillars.indices.map { count(pillars[it].earthBranch.name, branchSources[it]) },
            emptyList(),
        )
    }

    private fun restraintFactor(count: Int, isMonth: Boolean): Double = if (isMonth) {
        when {
            count <= 1 -> 1.0
            count == 2 -> 0.60
            count == 3 -> 0.36
            else -> 0.18
        }
    } else {
        when {
            count <= 1 -> 1.0
            count == 2 -> 0.80
            count == 3 -> 0.55
            else -> 0.30
        }
    }

    private fun rootGrade(qi: String, restraintCount: Int): String {
        val base = when (qi) { "本气" -> 0; "中气" -> 1; else -> 2 }
        val loss = when { restraintCount <= 2 -> 0; restraintCount == 3 -> 1; else -> 2 }
        return listOf("强根", "弱根", "微根")[(base + loss).coerceAtMost(2)]
    }

    private fun levelForScore(score: Int): DayMasterStrength = when {
        score >= 85 -> DayMasterStrength.FOLLOW_STRONG
        score >= 70 -> DayMasterStrength.STRONG
        score >= 60 -> DayMasterStrength.SLIGHTLY_STRONG
        score >= 40 -> DayMasterStrength.BALANCED
        score >= 25 -> DayMasterStrength.SLIGHTLY_WEAK
        score >= 10 -> DayMasterStrength.WEAK
        else -> DayMasterStrength.EXTREMELY_WEAK
    }

    private fun roleGroupByElement(dayElement: String, targetElement: String): RoleGroup = when {
        targetElement == dayElement -> RoleGroup.PEER
        GENERATES[targetElement] == dayElement -> RoleGroup.RESOURCE
        GENERATES[dayElement] == targetElement -> RoleGroup.OUTPUT
        CONTROLS[dayElement] == targetElement -> RoleGroup.WEALTH
        else -> RoleGroup.OFFICER
    }

    private fun producerOf(element: String): String = GENERATES.entries.firstOrNull { it.value == element }?.key.orEmpty()
    private fun controllerOf(element: String): String = CONTROLS.entries.firstOrNull { it.value == element }?.key.orEmpty()
    private fun pairMatches(a: String, b: String, rules: Set<String>): Boolean = (a + b) in rules || (b + a) in rules
    private fun pairValue(a: String, b: String, rules: Map<String, String>): String? = rules[a + b] ?: rules[b + a]
    private fun groupIndices(values: List<String>, needs: List<String>): List<Int> {
        val used = mutableSetOf<Int>()
        return needs.mapNotNull { need -> values.indices.firstOrNull { it !in used && values[it] == need }?.also { used += it } }
    }
    private fun round4(value: Double) = round(value * 10_000.0) / 10_000.0
    private fun f1(value: Double) = String.format(Locale.US, "%.1f", value)
}
