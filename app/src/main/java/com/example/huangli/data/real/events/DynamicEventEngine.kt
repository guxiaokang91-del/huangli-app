package com.example.huangli.data.real.events

import com.example.huangli.data.real.*
import com.example.huangli.domain.model.*
import com.tyme.sixtycycle.SixtyCycle

internal data class EventPower(val index: Int, val stem: String, val tenGod: String, val power: Double, val visible: Boolean, val evidence: String)
internal data class EventFacts(
    val snapshot: DynamicEventSnapshot,
    val contributions: List<EventPower>,
    val wealthElement: String,
    val spouseGods: Set<String>,
    val peachTargets: Set<String>,
    val vault: String,
)

internal object DynamicEventEngine {
    fun analyze(natal: List<EventPillar>, gender: BaziGender, pattern: BaziPattern, extras: List<EventPillar>): EventFacts {
        require(natal.size == 4 && natal.all { it.layer == EventLayer.NATAL })
        require(extras.none { it.layer == EventLayer.NATAL } && extras.map { it.layer }.distinct().size == extras.size)
        val pillars = natal + extras
        val cycles = pillars.map { SixtyCycle.fromName(it.pillar) }
        val dayStem = cycles[2].heavenStem.name
        val dayElement = BaziTenGodEngine.elementOfStem(dayStem)
        val branchWeights = BaziRuleConfig.branchPositionWeights + extras.map { EventRuleConfig.branchWeights.getValue(it.layer) }
        val stemWeights = BaziRuleConfig.stemPositionWeights + extras.mapIndexed { i, p -> i + 4 to EventRuleConfig.stemWeights.getValue(p.layer) }.toMap()
        val strength = BaziStrengthEngine.calculate(cycles, dayStem, branchWeights, stemWeights, pillars.map { it.label })
        val climateMonth = extras.firstOrNull { it.layer == EventLayer.MONTH }?.pillar?.takeLast(1)
        val useGod = BaziUseGodEngine.analyze(cycles, dayStem, pattern, strength, climateMonth)
        val contributions = buildList {
            stemWeights.forEach { (index, weight) ->
                val stem = cycles[index].heavenStem.name
                val god = BaziTenGodEngine.tenGod(dayStem, stem)
                add(EventPower(index, stem, god, weight, true, "${pillars[index].label}${pillars[index].pillar}天干$stem 为$god，力量$weight"))
            }
            cycles.forEachIndexed { index, cycle ->
                BaziRuleConfig.branches.getValue(cycle.earthBranch.name).hidden.forEach { qi ->
                    val power = branchWeights[index] * BaziRuleConfig.hiddenQiWeights.getValue(qi.qi) * strength.interaction.branchFactors[index]
                    val god = BaziTenGodEngine.tenGod(dayStem, qi.stem)
                    add(EventPower(index, qi.stem, god, power, false, "${pillars[index].label}${cycle.name}藏${qi.qi}${qi.stem}为$god，力量${"%.2f".format(power)}"))
                }
            }
        }
        val spouse = if (gender == BaziGender.MALE) setOf("正财", "偏财") else setOf("正官", "七杀")
        val wealthElement = BaziRuleConfig.controls.getValue(dayElement)
        val peachTargets = listOf(natal[0], natal[2]).map { p -> EventRuleConfig.peachByGroup.entries.first { p.pillar.takeLast(1) in it.key }.value }.toSet()
        val vault = EventRuleConfig.wealthVault.getValue(wealthElement)
        val relations = EventRelationEngine.analyze(pillars)
        val natalBranches = natal.map { it.pillar.takeLast(1) }
        val traditionalMarkers = TraditionalPersonalRuleEngine.natalPsychology(natalBranches).map {
            "${it.title}：${it.message}（${it.evidence}）"
        } + extras.firstOrNull { it.layer == EventLayer.YEAR }?.let { annual ->
            TraditionalPersonalRuleEngine.annualPsychology(natalBranches, annual.pillar.takeLast(1)).map {
                "${it.title}：${it.message}（${it.evidence}）"
            }
        }.orEmpty()
        return EventFacts(
            DynamicEventSnapshot(
                pillars, dayStem, strength.elementPowers,
                contributions.groupBy { it.tenGod }.mapValues { (_, powers) -> powers.sumOf { it.power } },
                strength.result, useGod, relations,
                listOf("夫妻宫：原局日支${natal[2].pillar.takeLast(1)}", "财星五行：$wealthElement", "传统${gender.displayName}命配偶星：${spouse.joinToString("、")}",
                    "年支、日支查桃花：${peachTargets.joinToString("、")}", "财库：$vault（库被冲不等于发财）", "原局格局：${pattern.name}；${pattern.basis}") +
                    listOf("辰、戌、丑、未墓库位置：" + pillars.filter { it.pillar.takeLast(1) in setOf("辰", "戌", "丑", "未") }.joinToString("、") { "${it.label}${it.pillar}" }.ifBlank { "未见" }) +
                    traditionalMarkers,
            ), contributions, wealthElement, spouse, peachTargets, vault,
        )
    }
}
