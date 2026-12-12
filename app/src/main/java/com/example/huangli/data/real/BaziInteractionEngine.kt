package com.example.huangli.data.real

import com.tyme.sixtycycle.SixtyCycle

internal data class BaziInteractionResult(
    val branchFactors: List<Double>,
    val evidence: List<String>,
    val transformationEvidence: List<String>,
)

/** 地支合冲刑害。冲刑只衰减原有力量，绝不删除地支或根气。 */
internal object BaziInteractionEngine {
    fun analyze(cycles: List<SixtyCycle>, labels: List<String> = pillarNames): BaziInteractionResult {
        require(cycles.size == labels.size)
        val branches = cycles.map { it.earthBranch.name }
        val factors = MutableList(cycles.size) { 1.0 }
        val evidence = mutableListOf<String>()

        for (left in branches.indices) {
            for (right in left + 1 until branches.size) {
                val pair = setOf(branches[left], branches[right])
                val relations = buildList {
                    if (pair in clashes) add("冲")
                    if (pair in harms) add("害")
                    if (pair in breaks) add("破")
                    if (pair == setOf("子", "卯")) add("刑")
                    if (branches[left] == branches[right] && branches[left] in selfPunishments) add("自刑")
                }
                relations.forEach { relation ->
                    val configName = if (relation == "自刑") "刑" else relation
                    val factor = BaziRuleConfig.relationFactors.getValue(configName)
                    factors[left] = (factors[left] * factor).coerceAtLeast(BaziRuleConfig.minimumBranchFactor)
                    factors[right] = (factors[right] * factor).coerceAtLeast(BaziRuleConfig.minimumBranchFactor)
                    evidence += "${labels[left]}${branches[left]}与${labels[right]}${branches[right]}$relation，双方力量×$factor，原支保留"
                }
            }
        }

        threePunishments.forEach { group ->
            if (group.all(branches::contains)) {
                val factor = BaziRuleConfig.relationFactors.getValue("刑")
                group.forEach { target ->
                    branches.forEachIndexed { index, branch ->
                        if (branch == target) factors[index] = (factors[index] * factor).coerceAtLeast(BaziRuleConfig.minimumBranchFactor)
                    }
                }
                evidence += "${group.joinToString("")}三刑，相关地支力量×$factor，原支保留"
            }
        }

        val transformations = mutableListOf<String>()
        sixCombinations.forEach { (pair, element) ->
            if (pair.all(branches::contains)) {
                transformations += judgeTransformation(pair, element, cycles, factors, "六合")
            }
        }
        threeCombinations.forEach { (group, element) ->
            if (group.all(branches::contains)) {
                transformations += judgeTransformation(group, element, cycles, factors, "三合")
            }
        }

        return BaziInteractionResult(
            branchFactors = factors,
            evidence = evidence.ifEmpty { listOf("${if (cycles.size == 4) "四支" else "各层地支"}未见直接冲、刑、害、破") },
            transformationEvidence = transformations.ifEmpty { listOf("命局未成六合或三合局") },
        )
    }

    private fun judgeTransformation(
        group: Set<String>,
        element: String,
        cycles: List<SixtyCycle>,
        factors: List<Double>,
        kind: String,
    ): String {
        val monthElement = BaziTenGodEngine.elementOfBranch(cycles[1].earthBranch.name)
        val hiddenElements = cycles.flatMap { cycle ->
            BaziRuleConfig.branches.getValue(cycle.earthBranch.name).hidden.map { BaziTenGodEngine.elementOfStem(it.stem) }
        }
        val visibleElements = cycles.map { BaziTenGodEngine.elementOfStem(it.heavenStem.name) }
        val involved = cycles.indices.filter { cycles[it].earthBranch.name in group }
        val inSeason = monthElement == element
        val momentum = visibleElements.count { it == element } + hiddenElements.count { it == element } * 0.35
        val inSeasonOrMomentum = inSeason || momentum >= 3.0
        val rooted = element in hiddenElements
        val exposed = element in visibleElements
        val unbroken = involved.all { factors[it] >= 0.75 }
        val conditions = listOf(inSeasonOrMomentum, rooted, unbroken)
        val missing = listOf("化神既未得令也未成势", "化神无根", "合局受严重冲刑破害")
            .filterIndexed { index, _ -> !conditions[index] }
        val groupText = group.joinToString("")
        return if (missing.isEmpty()) {
            val exposureText = if (exposed) "并已透干" else "但未透干，成化层级偏弱"
            "$groupText$kind 化$element：化神${if (inSeason) "得令" else "得势"}、有根、$exposureText，且无严重冲破，允许论化"
        } else {
            "$groupText$kind：只论合不论化（${missing.joinToString("、")}）"
        }
    }

    private val pillarNames = listOf("年支", "月支", "日支", "时支")
    private val clashes = setOf(
        setOf("子", "午"), setOf("丑", "未"), setOf("寅", "申"),
        setOf("卯", "酉"), setOf("辰", "戌"), setOf("巳", "亥"),
    )
    private val harms = setOf(
        setOf("子", "未"), setOf("丑", "午"), setOf("寅", "巳"),
        setOf("卯", "辰"), setOf("申", "亥"), setOf("酉", "戌"),
    )
    private val breaks = setOf(
        setOf("子", "酉"), setOf("午", "卯"), setOf("巳", "申"),
        setOf("寅", "亥"), setOf("辰", "丑"), setOf("戌", "未"),
    )
    private val selfPunishments = setOf("辰", "午", "酉", "亥")
    private val threePunishments = listOf(setOf("寅", "巳", "申"), setOf("丑", "未", "戌"))
    private val sixCombinations = mapOf(
        setOf("子", "丑") to "土", setOf("寅", "亥") to "木", setOf("卯", "戌") to "火",
        setOf("辰", "酉") to "金", setOf("巳", "申") to "水", setOf("午", "未") to "土",
    )
    private val threeCombinations = mapOf(
        setOf("申", "子", "辰") to "水", setOf("亥", "卯", "未") to "木",
        setOf("寅", "午", "戌") to "火", setOf("巳", "酉", "丑") to "金",
    )
}
