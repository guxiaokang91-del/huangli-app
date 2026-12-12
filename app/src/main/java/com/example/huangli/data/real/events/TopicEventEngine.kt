package com.example.huangli.data.real.events

import com.example.huangli.data.real.BaziRuleConfig
import com.example.huangli.data.real.BaziTenGodEngine
import com.example.huangli.domain.model.*

/** 各主题断事器共用结构化证据，不输出规则之外的生活事实。 */
internal object TopicEventEngine {
    fun analyze(
        facts: EventFacts,
        environment: EventStage? = null,
        topics: Set<EventTopic> = EventTopic.entries.toSet(),
    ): EventStage = EventStage(
        facts.snapshot, EventTopic.entries.filter(topics::contains).map { topic -> evaluate(topic, facts, environment?.report(topic)) },
    )

    private fun evaluate(topic: EventTopic, facts: EventFacts, environment: EventReport?): EventReport {
        val snapshot = facts.snapshot
        val pillars = snapshot.pillars
        val focus = if (pillars.size == 4) pillars.indices.toSet() else setOf(pillars.lastIndex)
        val gods = when (topic) {
            EventTopic.WEALTH -> setOf("正财", "偏财")
            EventTopic.CAREER -> setOf("正官", "七杀")
            EventTopic.MARRIAGE, EventTopic.ROMANCE -> facts.spouseGods
        }
        val theme = facts.contributions.filter { it.tenGod in gods }
        val relations = snapshot.relations.filter { relation -> relation.indices.any { it in focus } }
        val palaceRelations = relations.filter { 2 in it.indices && it.kind !in setOf("天干合", "天干冲") }
        val themeIndices = theme.map { it.index }.toSet()
        val starRelations = relations.filter { it.indices.any(themeIndices::contains) }
        val favorable = snapshot.useGod.ranking.filter { it.role in setOf("用神", "喜神") }.map { it.element }.toSet()
        val adverse = snapshot.useGod.ranking.filter { it.role in setOf("偏忌", "忌神") }.map { it.element }.toSet()
        val initial = EventRuleConfig.baseline
        val hits = mutableListOf(EventRuleHit("base", "初始工程基线", listOf("激活${initial.activation}、质量${initial.quality}、强度${initial.intensity}、稳定${initial.stability}；本版本规则指数未经现实概率校准"), EventDelta()))
        fun hit(id: String, title: String, evidence: List<String>) {
            require(evidence.isNotEmpty())
            hits += EventRuleHit(id, title, evidence, EventRuleConfig.deltas.getValue(id))
        }
        val themePower = theme.sumOf { it.power }
        if (themePower >= EventRuleConfig.themePowerThreshold) {
            hit("theme-present", "主题星有实际力量，仅表示主题基础", theme.map { it.evidence })
            theme.filter { it.visible }.takeIf { it.isNotEmpty() }?.let { hit("theme-exposed", "主题星透干，增加可见度而非直接定吉", it.map { p -> p.evidence }) }
            theme.filter { !it.visible }.takeIf { it.isNotEmpty() }?.let { hit("theme-rooted", "主题星在藏干有根，记录基础力量，不直接定吉", it.map { p -> p.evidence }) }
            val themeElement = BaziTenGodEngine.elementOfStem(theme.first().stem)
            if (themeElement in favorable) hit("theme-favorable", "主题星五行在当前喜用排序前列", listOf("$themeElement 为${snapshot.useGod.ranking.first { it.element == themeElement }.role}", "综合用${snapshot.useGod.comprehensiveUseGod}、喜${snapshot.useGod.comprehensiveJoyGod}"))
            if (themeElement in adverse) hit("theme-adverse", "主题星五行在当前偏忌或忌神位置", listOf("$themeElement 为${snapshot.useGod.ranking.first { it.element == themeElement }.role}"))
        }
        when (topic) {
        EventTopic.WEALTH -> {
            val wealth = themePower
            val all = facts.contributions.sumOf { it.power }.coerceAtLeast(0.01)
            if (wealth >= EventRuleConfig.themePowerThreshold) {
                if (!snapshot.strength.level.isWeakSide) hit("carrying-supported", "当前任财基础较有支撑", listOf(snapshot.strength.summary, snapshot.strength.rootText))
                else hit("carrying-weak", "当前身弱，财星出现不直接当成收益", listOf(snapshot.strength.summary, "财星有效力量${"%.2f".format(wealth)}"))
                val support = facts.contributions.filter { it.tenGod in setOf("正印", "偏印", "比肩", "劫财") && it.index in focus }
                if (snapshot.strength.level.isWeakSide && support.isNotEmpty()) hit("resource-peer-help", "印比补充生扶，改善任财条件", support.map { it.evidence })
                val output = facts.contributions.filter { it.tenGod in setOf("食神", "伤官") }
                if (output.sumOf { it.power } >= EventRuleConfig.themePowerThreshold && !snapshot.strength.level.isWeakSide) hit("output-wealth", "食伤与财形成相生链条且有任财基础", output.map { it.evidence } + theme.map { it.evidence })
                val peers = facts.contributions.filter { it.tenGod in setOf("比肩", "劫财") }
                if (!snapshot.strength.level.isWeakSide && peers.sumOf { it.power } / all >= EventRuleConfig.strongShare) hit("peer-contend", "比劫力量较重且财星存在，列竞争和守财压力", peers.map { it.evidence })
            }
            val vaultRelations = relations.filter { r -> r.indices.any { pillars[it].pillar.takeLast(1) == facts.vault } && r.kind in EventRuleConfig.disruptive }
            if (vaultRelations.isNotEmpty()) hit("vault-trigger", "财库受引动，只提高事件强度，不等于开库发财", vaultRelations.map { it.evidence } + "财星五行${facts.wealthElement}，按配置查库${facts.vault}")
        }
        EventTopic.CAREER -> {
            if (themePower >= EventRuleConfig.themePowerThreshold) {
                val currentResource = facts.contributions.filter {
                    it.index in focus && it.tenGod in setOf("正印", "偏印")
                }
                if (!snapshot.strength.level.isWeakSide || currentResource.isNotEmpty()) {
                    hit(
                        "official-supported",
                        "日主有承担官杀的条件",
                        listOf(snapshot.strength.summary, snapshot.strength.rootText) + currentResource.map { it.evidence },
                    )
                } else {
                    hit(
                        "official-pressure",
                        "官杀对身弱日主形成压力",
                        theme.map { it.evidence } + snapshot.strength.summary,
                    )
                }
                if (currentResource.isNotEmpty()) {
                    hit(
                        "official-resource-chain",
                        "官杀与印星构成官印相生线索",
                        theme.map { it.evidence } + currentResource.map { it.evidence },
                    )
                }
                val currentOutput = facts.contributions.filter {
                    it.index in focus && it.tenGod in setOf("食神", "伤官")
                }
                if (theme.any { it.tenGod == "七杀" } && currentOutput.isNotEmpty()) {
                    hit(
                        "output-controls-killing",
                        "食伤制杀，增加化解压力的线索",
                        theme.filter { it.tenGod == "七杀" }.map { it.evidence } + currentOutput.map { it.evidence },
                    )
                }
                if (theme.any { it.tenGod == "正官" } && currentOutput.any { it.tenGod == "伤官" }) {
                    hit(
                        "hurting-official",
                        "伤官见官，职位与规则关系易生摩擦",
                        theme.filter { it.tenGod == "正官" }.map { it.evidence } +
                            currentOutput.filter { it.tenGod == "伤官" }.map { it.evidence },
                    )
                }
            }
        }
        EventTopic.MARRIAGE, EventTopic.ROMANCE -> {
            val palaceElement = BaziTenGodEngine.elementOfBranch(pillars[2].pillar.takeLast(1))
            if (topic == EventTopic.MARRIAGE && palaceElement in favorable) hit("palace-favorable", "夫妻宫五行获得动态喜用支持", listOf("原局日支${pillars[2].pillar.takeLast(1)}属$palaceElement，为当前${snapshot.useGod.ranking.first { it.element == palaceElement }.role}"))
            if (topic == EventTopic.MARRIAGE && palaceElement in adverse) hit("palace-adverse", "夫妻宫五行处于动态偏忌或忌神位置", listOf("原局日支${pillars[2].pillar.takeLast(1)}属$palaceElement，为当前${snapshot.useGod.ranking.first { it.element == palaceElement }.role}"))
            val palaceCombines = palaceRelations.filter { it.kind in EventRuleConfig.combining }
            val palaceChanges = palaceRelations.filter { it.kind in EventRuleConfig.disruptive }
            if (topic == EventTopic.MARRIAGE && palaceCombines.isNotEmpty()) hit("palace-combine", "夫妻宫被合引动，不直接等于结婚", palaceCombines.map { it.evidence })
            if (palaceChanges.isNotEmpty()) hit("palace-change", "夫妻宫受冲刑害破，表示变化压力，不直接等于离婚", palaceChanges.map { it.evidence })
            val peaches = pillars.indices.filter { pillars[it].pillar.takeLast(1) in facts.peachTargets }
            if (topic == EventTopic.ROMANCE && peaches.isNotEmpty()) {
                val evidence = peaches.map { "${pillars[it].label}${pillars[it].pillar}命中年支/日支查得桃花${facts.peachTargets.joinToString("、")}" }
                hit("peach-present", "桃花信号提高感情机会，不等于婚姻", evidence)
                val peachElements = peaches.map { BaziTenGodEngine.elementOfBranch(pillars[it].pillar.takeLast(1)) }.toSet()
                if (peachElements.any { it in favorable }) hit("peach-favorable", "桃花所涉五行有喜用支持", evidence + "当前喜用${favorable.joinToString("、")}")
                if (peachElements.any { it in adverse }) hit("peach-adverse", "桃花所涉五行亦有忌性，质量与数量分开", evidence + "当前偏忌/忌${adverse.joinToString("、")}")
                if (peaches.map { pillars[it].pillar.takeLast(1) }.distinct().size > 1 || palaceChanges.isNotEmpty()) hit("complex-relationship", "桃花多源或同时宫位受扰，列关系复杂倾向", evidence + palaceChanges.map { it.evidence })
            }
            if (topic == EventTopic.ROMANCE) facts.contributions.filter { it.tenGod in setOf("食神", "伤官") && it.index in focus }
                .takeIf { it.isNotEmpty() }?.let { hit("expression", "食伤带来表达、社交主题，未直接判为良缘", it.map { p -> p.evidence }) }
        }
        }
        starRelations.filter { it.kind in EventRuleConfig.combining }.takeIf { it.isNotEmpty() }?.let { hit("star-combine", "主题星所在柱发生合，事件被引动", it.map { r -> r.evidence }) }
        starRelations.filter { it.kind in EventRuleConfig.disruptive }.takeIf { it.isNotEmpty() }?.let { hit("star-change", "主题星所在柱受扰，稳定性承压", it.map { r -> r.evidence }) }
        val relatedIndices = themeIndices + when (topic) {
            EventTopic.WEALTH -> emptySet()
            EventTopic.CAREER -> emptySet()
            EventTopic.MARRIAGE -> setOf(2)
            EventTopic.ROMANCE -> setOf(2) + pillars.indices.filter { pillars[it].pillar.takeLast(1) in facts.peachTargets }
        }
        val themeRelations = relations.filter { it.indices.any(relatedIndices::contains) }
        themeRelations.filter { it.kind in setOf("伏吟", "反吟") }.takeIf { it.isNotEmpty() }?.let { hit("repeat-trigger", "主题关联伏吟或反吟增加反复、变化强度，不自动判吉凶", it.map { r -> r.evidence }) }
        themeRelations.filter { it.kind in setOf("三合", "三会") }.takeIf { it.isNotEmpty() }?.let { hit("group-trigger", "主题关联补成三合或三会，表示结构被引动，不直接论化", it.map { r -> r.evidence }) }

        val layerSignals = pillars.indices.filter { it >= 4 }.associateWith { index ->
            val powerSignals = facts.contributions.filter { contribution ->
                contribution.index == index && (contribution.tenGod in gods ||
                    topic == EventTopic.WEALTH && themePower >= EventRuleConfig.themePowerThreshold &&
                    (contribution.tenGod in setOf("食神", "伤官") || snapshot.strength.level.isWeakSide && contribution.tenGod in setOf("正印", "偏印", "比肩", "劫财")) ||
                    topic == EventTopic.CAREER && themePower >= EventRuleConfig.themePowerThreshold &&
                    contribution.tenGod in setOf("正印", "偏印", "食神", "伤官"))
            }.map { it.evidence }
            val relationSignals = snapshot.relations.filter {
                index in it.indices && when (topic) {
                    EventTopic.WEALTH, EventTopic.CAREER -> it.indices.any(themeIndices::contains)
                    EventTopic.MARRIAGE, EventTopic.ROMANCE -> 2 in it.indices
                }
            }.map { it.evidence }
            val peachSignal = if (topic == EventTopic.ROMANCE && pillars[index].pillar.takeLast(1) in facts.peachTargets) listOf("${pillars[index].label}${pillars[index].pillar}带入桃花") else emptyList()
            powerSignals + relationSignals + peachSignal
        }
        layerSignals[pillars.lastIndex]?.takeIf { it.isNotEmpty() }?.let { hit("layer-trigger", "当前新增层带入主题信号", it) }
        val timingLayers = setOf(EventLayer.DECADE, EventLayer.YEAR, EventLayer.MONTH)
        if (timingLayers.all { layer -> layerSignals.any { (index, reasons) -> pillars[index].layer == layer && reasons.isNotEmpty() } }) {
            hit("timing-overlap", "大运、流年、流月主题信号重叠，应期提高但不保证事件发生", layerSignals.values.flatten())
        }
        environment?.let { parent ->
            fun sources(positive: Boolean) = parent.triggeredRules.filter { if (positive) it.delta.quality > 0 else it.delta.quality < 0 }
                .flatMap { it.evidence }.distinct().map { "上层依据：$it" }
            if (parent.qualityScore >= EventRuleConfig.highScore) hit("environment-support", "上层主题质量提供环境支持", listOf("上层${topic.displayName}质量${"%.1f".format(parent.qualityScore)}", "来源规则：${parent.triggeredRules.joinToString { it.ruleId }}") + sources(true))
            if (parent.qualityScore <= 100 - EventRuleConfig.highScore) hit("environment-pressure", "上层主题环境仍有压力", listOf("上层${topic.displayName}质量${"%.1f".format(parent.qualityScore)}", "来源规则：${parent.triggeredRules.joinToString { it.ruleId }}") + sources(false))
        }
        val base = EventRuleConfig.baseline
        return report(topic,
            (base.activation + hits.sumOf { it.delta.activation }).coerceIn(0.0, 100.0),
            (base.quality + hits.sumOf { it.delta.quality }).coerceIn(0.0, 100.0),
            (base.intensity + hits.sumOf { it.delta.intensity }).coerceIn(0.0, 100.0),
            (base.stability + hits.sumOf { it.delta.stability }).coerceIn(0.0, 100.0),
            hits, snapshot.tenGodPowers,
        )
    }

    fun report(topic: EventTopic, activation: Double, quality: Double, intensity: Double, stability: Double, hits: List<EventRuleHit>, godPowers: Map<String, Double>): EventReport {
        val w = EventRuleConfig.compositeWeights
        val composite = activation * w[0] + quality * w[1] + stability * w[2]
        val components = mapOf("激活" to activation, "质量" to quality, "强度" to intensity, "稳定" to stability, "逆质量" to 100 - quality, "逆稳定" to 100 - stability, "综合" to composite) +
            listOf("正财", "偏财", "正官", "七杀").associate { god -> "${god}力量" to (godPowers.getOrDefault(god, 0.0) / godPowers.values.sum().coerceAtLeast(0.01) / EventRuleConfig.strongShare * 100).coerceIn(0.0, 100.0) }
        val metrics = EventRuleConfig.metrics.getValue(topic).map { (label, weights) ->
            EventMetric(label, weights.entries.sumOf { components.getValue(it.key) * it.value }, weights.entries.joinToString(" + ") { "${it.key}${"%.1f".format(components.getValue(it.key))}×${it.value}" })
        }
        val summary = when {
            stability < EventRuleConfig.lowStability -> when (topic) {
                EventTopic.WEALTH -> "财富事件波动较大的阶段"
                EventTopic.CAREER -> "工作与职位变动压力较大的阶段"
                else -> "关系变化较大的阶段"
            }
            composite >= EventRuleConfig.highScore -> when (topic) {
                EventTopic.WEALTH -> "财富机会相对增强期"
                EventTopic.CAREER -> "职位责任与发展条件相对较好的阶段"
                else -> "关系质量与推进条件相对较好的阶段"
            }
            activation >= EventRuleConfig.highActivation -> when (topic) {
                EventTopic.WEALTH -> "财富主题较活跃，仍需区分机会与压力"
                EventTopic.CAREER -> "官运主题被引动，职位机会与工作压力需分开看"
                else -> "婚恋关系高激活窗口，激活不等于结果"
            }
            else -> "${topic.displayName}信号较为平缓，未达到高分窗口阈值"
        }
        val auditedHits = hits + EventRuleHit("composite-and-text", "综合指数与断语模板", listOf("激活×${w[0]} + 质量×${w[1]} + 稳定×${w[2]} = ${"%.2f".format(composite)}", "模板阈值：高分${EventRuleConfig.highScore}、高激活${EventRuleConfig.highActivation}、低稳定${EventRuleConfig.lowStability}", summary), EventDelta())
        return EventReport(topic, activation, quality, intensity, stability, composite,
            hits.filter { it.delta.quality > 0 || it.delta.stability > 0 }.map { it.title },
            hits.filter { it.delta.quality < 0 || it.delta.stability < 0 }.map { it.title },
            auditedHits, metrics, summary)
    }
}
