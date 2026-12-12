package com.example.huangli.data.real.events

import com.example.huangli.domain.model.EventLayer
import com.example.huangli.domain.model.EventPeriodAnalysis
import com.example.huangli.domain.model.EventReport
import com.example.huangli.domain.model.EventTopic
import com.example.huangli.domain.model.LifeTrajectory
import com.example.huangli.domain.model.LifeYearPoint
import com.example.huangli.domain.model.MarriageStatus

enum class DirectForecastTone { GOOD, WARNING, MIXED, QUIET }

/** 面向用户的直白结论。priority 只用于挑选重点年/月，不在界面显示。 */
data class DirectForecast(
    val topic: EventTopic,
    val headline: String,
    val detail: String,
    val reasons: List<String>,
    val tone: DirectForecastTone,
    internal val opportunityPriority: Int = 0,
    internal val riskPriority: Int = 0,
    internal val isLayerTriggered: Boolean = false,
    internal val isMarriageWindow: Boolean = false,
    internal val isMarriageTiming: Boolean = false,
    internal val peachType: String? = null,
)

data class MarriageContext(
    val status: MarriageStatus = MarriageStatus.UNKNOWN,
    val marriageYear: Int? = null,
)

data class YearForecastHighlight(
    val point: LifeYearPoint,
    val title: String,
    val detail: String,
)

data class LifeForecastHighlights(
    val wealthGain: List<YearForecastHighlight>,
    val wealthRisk: List<YearForecastHighlight>,
    val marriage: List<YearForecastHighlight>,
    val romance: List<YearForecastHighlight>,
)

data class MonthForecastHighlight(
    val index: Int,
    val period: EventPeriodAnalysis,
    val title: String,
    val detail: String,
)

data class MonthForecastHighlights(
    val wealthGain: List<MonthForecastHighlight>,
    val wealthRisk: List<MonthForecastHighlight>,
    val marriage: List<MonthForecastHighlight>,
    val romance: List<MonthForecastHighlight>,
)

data class TopicYearHighlights(
    val opportunities: List<YearForecastHighlight>,
    val cautions: List<YearForecastHighlight>,
)

data class TopicMonthHighlights(
    val opportunities: List<MonthForecastHighlight>,
    val cautions: List<MonthForecastHighlight>,
)

/**
 * 把结构化命中规则翻译成明确的“重点年 / 应期月”。
 * 这里不凭综合分套模板：出现主题星只算线索，必须由当前流年或流月实际引动才入选。
 */
object DirectForecastEngine {
    private val wealthGood = mapOf(
        "output-wealth" to 5,
        "carrying-supported" to 4,
        "resource-peer-help" to 5,
        "theme-favorable" to 3,
        "environment-support" to 2,
        "timing-overlap" to 3,
        "star-combine" to 2,
        "group-trigger" to 2,
    )
    private val wealthRisk = mapOf(
        "carrying-weak" to 5,
        "peer-contend" to 5,
        "theme-adverse" to 3,
        "star-change" to 4,
        "vault-trigger" to 3,
        "repeat-trigger" to 2,
        "environment-pressure" to 3,
    )
    private val careerGood = mapOf(
        "official-supported" to 5,
        "official-resource-chain" to 5,
        "output-controls-killing" to 4,
        "theme-favorable" to 3,
        "environment-support" to 2,
        "timing-overlap" to 3,
        "star-combine" to 2,
        "group-trigger" to 2,
    )
    private val careerRisk = mapOf(
        "official-pressure" to 6,
        "hurting-official" to 5,
        "theme-adverse" to 3,
        "star-change" to 4,
        "repeat-trigger" to 2,
        "environment-pressure" to 3,
    )
    private val relationshipGood = mapOf(
        "palace-combine" to 5,
        "star-combine" to 3,
        "theme-favorable" to 3,
        "palace-favorable" to 3,
        "environment-support" to 2,
        "timing-overlap" to 3,
        "theme-exposed" to 1,
        "theme-rooted" to 1,
    )
    private val relationshipRisk = mapOf(
        "palace-change" to 6,
        "complex-relationship" to 5,
        "star-change" to 4,
        "theme-adverse" to 3,
        "peach-adverse" to 3,
        "palace-adverse" to 3,
        "repeat-trigger" to 2,
        "environment-pressure" to 3,
    )

    fun forecast(
        report: EventReport,
        layer: EventLayer,
        marriageContext: MarriageContext = MarriageContext(),
        periodYear: Int? = null,
    ): DirectForecast {
        val ids = ids(report)
        val triggered = layerTriggerEvidence(report, layer).isNotEmpty()
        return when (report.eventType) {
            EventTopic.WEALTH -> wealth(report, ids, triggered)
            EventTopic.CAREER -> career(report, ids, triggered)
            EventTopic.ROMANCE -> romance(report, ids, triggered, layer)
            EventTopic.MARRIAGE -> marriage(report, ids, triggered, marriageContext, periodYear)
        }
    }

    fun topicLifeHighlights(
        life: LifeTrajectory,
        topic: EventTopic,
        limit: Int = 8,
        marriageContext: MarriageContext = MarriageContext(),
    ): TopicYearHighlights {
        data class Candidate(val point: LifeYearPoint, val forecast: DirectForecast)
        val candidates = life.years.map { point ->
            Candidate(point, forecast(point.analysis.report(topic), EventLayer.YEAR, marriageContext, point.year))
        }
        fun select(eligible: (DirectForecast) -> Boolean, priority: (DirectForecast) -> Int): List<YearForecastHighlight> =
            candidates.filter { eligible(it.forecast) }
                .sortedWith(compareByDescending<Candidate> { priority(it.forecast) }.thenBy { it.point.year })
                .take(limit).sortedBy { it.point.year }
                .map { YearForecastHighlight(it.point, it.forecast.headline, it.forecast.detail) }
        val opportunityEligible: (DirectForecast) -> Boolean = when (topic) {
            EventTopic.MARRIAGE -> { value -> value.isMarriageTiming }
            EventTopic.ROMANCE -> { value -> value.peachType != null && value.peachType != "复杂桃花" }
            else -> { value -> value.isLayerTriggered && value.opportunityPriority >= 7 && value.opportunityPriority >= value.riskPriority }
        }
        val cautionEligible: (DirectForecast) -> Boolean = when (topic) {
            EventTopic.ROMANCE -> { value -> value.peachType == "复杂桃花" }
            EventTopic.MARRIAGE -> { value -> value.isLayerTriggered && value.riskPriority >= 5 && !value.isMarriageTiming }
            else -> { value -> value.isLayerTriggered && value.riskPriority >= 5 }
        }
        return TopicYearHighlights(
            select(opportunityEligible) { it.opportunityPriority + if (topic == EventTopic.MARRIAGE) it.riskPriority else -it.riskPriority / 2 },
            select(cautionEligible) { it.riskPriority },
        )
    }

    fun topicMonthHighlights(
        months: List<EventPeriodAnalysis>,
        topic: EventTopic,
        limit: Int = 3,
        marriageContext: MarriageContext = MarriageContext(),
        periodYear: Int? = null,
    ): TopicMonthHighlights {
        data class Candidate(val index: Int, val period: EventPeriodAnalysis, val forecast: DirectForecast)
        val candidates = months.mapIndexed { index, period ->
            Candidate(index, period, forecast(period.report(topic), EventLayer.MONTH, marriageContext, periodYear))
        }
        fun select(eligible: (DirectForecast) -> Boolean, priority: (DirectForecast) -> Int): List<MonthForecastHighlight> =
            candidates.filter { eligible(it.forecast) }
                .sortedWith(compareByDescending<Candidate> { priority(it.forecast) }.thenBy { it.index })
                .take(limit).sortedBy { it.index }
                .map { MonthForecastHighlight(it.index, it.period, it.forecast.headline, it.forecast.detail) }
        val opportunityEligible: (DirectForecast) -> Boolean = when (topic) {
            EventTopic.MARRIAGE -> { value -> value.isMarriageTiming }
            EventTopic.ROMANCE -> { value -> value.peachType != null && value.peachType != "复杂桃花" }
            else -> { value -> value.isLayerTriggered && value.opportunityPriority >= 7 && value.opportunityPriority >= value.riskPriority }
        }
        val cautionEligible: (DirectForecast) -> Boolean = when (topic) {
            EventTopic.ROMANCE -> { value -> value.peachType == "复杂桃花" }
            EventTopic.MARRIAGE -> { value -> value.isLayerTriggered && value.riskPriority >= 5 && !value.isMarriageTiming }
            else -> { value -> value.isLayerTriggered && value.riskPriority >= 5 }
        }
        return TopicMonthHighlights(
            select(opportunityEligible) { it.opportunityPriority + if (topic == EventTopic.MARRIAGE) it.riskPriority else -it.riskPriority / 2 },
            select(cautionEligible) { it.riskPriority },
        )
    }

    fun lifeHighlights(life: LifeTrajectory, limit: Int = 8, marriageContext: MarriageContext = MarriageContext()): LifeForecastHighlights {
        data class Candidate(val point: LifeYearPoint, val forecast: DirectForecast)
        val years = life.years.map { point ->
            point to EventTopic.entries.associateWith { forecast(point.analysis.report(it), EventLayer.YEAR, marriageContext, point.year) }
        }
        fun highlights(topic: EventTopic, eligible: (DirectForecast) -> Boolean, priority: (DirectForecast) -> Int,
            title: (DirectForecast) -> String): List<YearForecastHighlight> = years.mapNotNull { (point, forecasts) ->
            val result = forecasts.getValue(topic)
            if (!eligible(result)) null else Candidate(point, result)
        }.sortedWith(compareByDescending<Candidate> { priority(it.forecast) }.thenBy { it.point.year })
            .take(limit).sortedBy { it.point.year }
            .map { YearForecastHighlight(it.point, title(it.forecast), it.forecast.detail) }

        return LifeForecastHighlights(
            wealthGain = highlights(EventTopic.WEALTH,
                { it.isLayerTriggered && it.opportunityPriority >= 7 && it.opportunityPriority >= it.riskPriority },
                { it.opportunityPriority - it.riskPriority / 2 },
                { if (it.riskPriority >= 5) "有进账机会，也要防破财" else "发财机会较强" }),
            wealthRisk = highlights(EventTopic.WEALTH,
                { it.isLayerTriggered && it.riskPriority >= 5 },
                { it.riskPriority }, { if (it.opportunityPriority >= 7) "有进账也易破财" else "破财风险高" }),
            marriage = highlights(EventTopic.MARRIAGE,
                { it.isMarriageTiming },
                { it.opportunityPriority + it.riskPriority }, { it.headline }),
            romance = highlights(EventTopic.ROMANCE,
                { it.peachType != null },
                { it.opportunityPriority + it.riskPriority }, { it.peachType ?: "桃花被引动" }),
        )
    }

    fun monthHighlights(
        months: List<EventPeriodAnalysis>,
        limit: Int = 3,
        marriageContext: MarriageContext = MarriageContext(),
        periodYear: Int? = null,
    ): MonthForecastHighlights {
        data class Candidate(val index: Int, val period: EventPeriodAnalysis, val forecast: DirectForecast)
        val candidates = months.flatMapIndexed { index, period ->
            EventTopic.entries.map { Candidate(index, period, forecast(period.report(it), EventLayer.MONTH, marriageContext, periodYear)) }
        }
        fun highlights(topic: EventTopic, eligible: (DirectForecast) -> Boolean, priority: (DirectForecast) -> Int,
            title: (DirectForecast) -> String): List<MonthForecastHighlight> = candidates
            .filter { it.forecast.topic == topic && eligible(it.forecast) }
            .sortedWith(compareByDescending<Candidate> { priority(it.forecast) }.thenBy { it.index })
            .take(limit).sortedBy { it.index }
            .map { MonthForecastHighlight(it.index, it.period, title(it.forecast), it.forecast.detail) }

        return MonthForecastHighlights(
            wealthGain = highlights(EventTopic.WEALTH,
                { it.isLayerTriggered && it.opportunityPriority >= 7 && it.opportunityPriority >= it.riskPriority },
                { it.opportunityPriority - it.riskPriority / 2 },
                { if (it.riskPriority >= 5) "有进账，也要防破财" else "进财机会较强月" }),
            wealthRisk = highlights(EventTopic.WEALTH,
                { it.isLayerTriggered && it.riskPriority >= 5 },
                { it.riskPriority }, { if (it.opportunityPriority >= 7) "有进有出，防破财" else "防破财月" }),
            marriage = highlights(EventTopic.MARRIAGE,
                { it.isMarriageTiming },
                { it.opportunityPriority + it.riskPriority }, { it.headline }),
            romance = highlights(EventTopic.ROMANCE,
                { it.peachType != null },
                { it.opportunityPriority + it.riskPriority }, { it.peachType ?: "桃花月" }),
        )
    }

    private fun wealth(report: EventReport, ids: Set<String>, triggered: Boolean): DirectForecast {
        val good = priority(ids, wealthGood)
        val risk = priority(ids, wealthRisk)
        val weakButHelped = "carrying-weak" in ids && "resource-peer-help" in ids &&
            ids.any { it in setOf("star-combine", "theme-exposed", "theme-rooted") }
        val headline: String
        val detail: String
        val tone: DirectForecastTone
        when {
            !triggered -> {
                headline = "本层没有直接引动财运"
                detail = "命盘虽可能有财星，但这个流年或流月没有形成明确应期，不列为发财或破财重点。"
                tone = DirectForecastTone.QUIET
            }
            good >= 7 && risk < 5 -> {
                headline = "进财机会较强"
                detail = wealthGoodDetail(ids)
                tone = DirectForecastTone.GOOD
            }
            good >= 7 && risk >= 5 -> {
                headline = if (weakButHelped) "有进财，但赚得较辛苦" else "有进财机会，但也容易破财"
                detail = if (weakButHelped) {
                    "原本任财偏吃力，但当前印比已来帮身，财星又被透出或合动，因此不能只断破财：能有实际进账，同时要防投入大、回款慢或赚后又支出。"
                } else {
                    "有赚钱线索，但竞争、承接能力或财星受扰也同时出现；赚到后先守住，避免重仓、担保和冲动支出。"
                }
                tone = DirectForecastTone.MIXED
            }
            risk >= 5 -> {
                headline = "破财风险高"
                detail = wealthRiskDetail(ids)
                tone = DirectForecastTone.WARNING
            }
            good > risk -> {
                headline = "有进财线索，但力度一般"
                detail = "可以留意工作收入、项目回款或能力变现，但条件没有同时到齐，不列为明显发财期。"
                tone = DirectForecastTone.MIXED
            }
            else -> {
                headline = "财务容易有进有出"
                detail = "钱财事件会被带动，但有利条件不足，重点是控制支出和回款风险。"
                tone = DirectForecastTone.WARNING
            }
        }
        return DirectForecast(EventTopic.WEALTH, headline, detail, reasons(report, wealthGood.keys + wealthRisk.keys + "layer-trigger"),
            tone, good, risk, triggered)
    }

    private fun career(report: EventReport, ids: Set<String>, triggered: Boolean): DirectForecast {
        val good = priority(ids, careerGood)
        val risk = priority(ids, careerRisk)
        val headline: String
        val detail: String
        val tone: DirectForecastTone
        when {
            !triggered -> {
                headline = "本层没有直接引动官运"
                detail = "原局即使有官杀，这个流年或流月没有带来明确的职位应期，不列为升职或工作变动重点。"
                tone = DirectForecastTone.QUIET
            }
            good >= 7 && risk < 5 -> {
                headline = "职位发展机会较强"
                detail = careerGoodDetail(ids)
                tone = DirectForecastTone.GOOD
            }
            good >= 7 && risk >= 5 -> {
                headline = "有职位机会，也伴随较大压力"
                detail = "工作责任和职位机会被带动，但考核、规则摩擦或承压问题也同时存在；适合凭成果争取，先把职责、权限和条件说清楚。"
                tone = DirectForecastTone.MIXED
            }
            risk >= 5 -> {
                headline = "工作与职位压力较高"
                detail = careerRiskDetail(ids)
                tone = DirectForecastTone.WARNING
            }
            good > risk -> {
                headline = "有工作发展线索，力度一般"
                detail = "工作职责或职位方面有动静，但支持条件还没有集中到足以判断明显晋升的程度。"
                tone = DirectForecastTone.MIXED
            }
            else -> {
                headline = "工作事务增多，先稳住职责"
                detail = "官运主题虽被带动，但有利条件不足，先处理好任务、考核和与规则相关的事情。"
                tone = DirectForecastTone.WARNING
            }
        }
        return DirectForecast(
            EventTopic.CAREER, headline, detail,
            reasons(report, careerGood.keys + careerRisk.keys + "layer-trigger"),
            tone, good, risk, triggered,
        )
    }

    private fun romance(report: EventReport, ids: Set<String>, triggered: Boolean, layer: EventLayer): DirectForecast {
        val peachEvidence = layerTriggerEvidence(report, layer).filter { it.contains("带入桃花") }
        val pillar = peachEvidence.firstNotNullOfOrNull { evidence ->
            Regex("(?:流年|流月)([甲乙丙丁戊己庚辛壬癸][子丑寅卯辰巳午未申酉戌亥])带入桃花")
                .find(evidence)?.groupValues?.get(1)
        }
        val branch = pillar?.takeLast(1)
        val good = priority(ids, relationshipGood) +
            (if ("peach-favorable" in ids) 4 else 0) +
            (if ("expression" in ids) 1 else 0)
        val risk = priority(ids, relationshipRisk)
        val type = when {
            pillar == null -> null
            ids.any { it in setOf("complex-relationship", "peach-adverse", "palace-change", "star-change") } -> "复杂桃花"
            "peach-favorable" in ids && risk < 5 -> "正缘倾向桃花"
            else -> "社交桃花"
        }
        val branchName = branch?.let { "$it${mapOf("子" to "水", "卯" to "木", "午" to "火", "酉" to "金")[it].orEmpty()}桃花" }
        val headline = if (type == null) "没有新增桃花应期" else "$type · ${branchName ?: "四桃花"}"
        val detail = when (type) {
            "正缘倾向桃花" -> "${pillar}带入${branchName}，桃花本身得喜用或夫妻宫有支持，适合认真认识、观察是否能稳定相处。"
            "复杂桃花" -> "${pillar}带入${branchName}，同时见夫妻宫受扰、桃花带忌或多重牵扯；容易暧昧、反复或关系不清。"
            "社交桃花" -> "${pillar}带入${branchName}，更偏认识新人、社交活跃和产生好感；尚未出现足够的稳定婚缘条件。"
            else -> if (triggered) "本层虽有感情线索，但不是流年或流月直接带入四桃花，不把它说成桃花应期。" else "当前没有由这个流年或流月直接带入子、午、卯、酉桃花。"
        }
        val tone = when (type) {
            "正缘倾向桃花" -> DirectForecastTone.GOOD
            "复杂桃花" -> DirectForecastTone.WARNING
            "社交桃花" -> DirectForecastTone.MIXED
            else -> DirectForecastTone.QUIET
        }
        return DirectForecast(EventTopic.ROMANCE, headline, detail,
            reasons(report, relationshipGood.keys + relationshipRisk.keys + setOf("peach-present", "peach-favorable", "peach-adverse", "expression", "layer-trigger")),
            tone, good, risk, triggered, peachType = type)
    }

    private fun marriage(
        report: EventReport,
        ids: Set<String>,
        triggered: Boolean,
        context: MarriageContext,
        periodYear: Int?,
    ): DirectForecast {
        val good = priority(ids, relationshipGood)
        val risk = priority(ids, relationshipRisk)
        val relationshipMoved = "palace-combine" in ids || "star-combine" in ids
        val supported = ids.any { it in setOf("theme-favorable", "palace-favorable", "environment-support", "timing-overlap") }
        val marriageWindow = triggered && relationshipMoved && supported && good >= 7 && good > risk
        val strongMarriageTiming = triggered && "palace-combine" in ids && "star-combine" in ids &&
            "theme-present" in ids && ids.any { it in setOf("theme-exposed", "theme-rooted") }
        val marriageTiming = marriageWindow || strongMarriageTiming
        val recordedMarriageYear = context.status == MarriageStatus.MARRIED &&
            context.marriageYear != null && periodYear == context.marriageYear
        val afterKnownMarriage = context.status == MarriageStatus.MARRIED &&
            (periodYear == null || context.marriageYear == null || periodYear > context.marriageYear)
        val headline: String
        val detail: String
        val tone: DirectForecastTone
        when {
            recordedMarriageYear && marriageTiming -> {
                headline = "已记录的结婚应期命中"
                detail = "这一年夫妻宫与配偶星同时被引动，合冲并见表示关系大事落实伴随现实磨合；与你已填写的结婚年份一致。"
                tone = DirectForecastTone.GOOD
            }
            afterKnownMarriage && marriageTiming -> {
                headline = "夫妻关系大事被引动"
                detail = if (risk >= good) {
                    "你的资料已是已婚，这里不再解读为首次结婚或订婚。合冲同时引动夫妻宫和配偶星，更像共同家庭决定、关系磨合或相处方式改变。"
                } else {
                    "你的资料已是已婚，这里不再提示首次结婚。夫妻宫或配偶星得到支持，适合推进家庭共同事项、改善关系或完成重要约定。"
                }
                tone = if (risk >= good) DirectForecastTone.WARNING else DirectForecastTone.GOOD
            }
            strongMarriageTiming -> {
                headline = "结婚应期强，合冲同时出现"
                detail = "夫妻宫与配偶星同时被当前时间层引动，即使伴随冲扰，也不能用“不宜结婚”直接否决；它表示结婚、同居、分合或关系定性等大事容易落实，吉凶需另看关系质量。"
                tone = DirectForecastTone.MIXED
            }
            marriageWindow -> {
                headline = "适合结婚、订婚的重点窗口"
                detail = "配偶星或夫妻宫被当前时间层引动，同时有喜用或上层运势支持，适合把稳定关系推进到订婚、领证或婚礼安排。"
                tone = DirectForecastTone.GOOD
            }
            triggered && relationshipMoved && risk >= good -> {
                headline = "关系会动，但不宜仓促结婚"
                detail = "配偶星或夫妻宫虽被引动，却同时受冲刑害破或不利条件影响；容易做出关系决定，但稳定条件不足。"
                tone = DirectForecastTone.WARNING
            }
            triggered && relationshipMoved -> {
                headline = "有谈婚论嫁信号，还需观察"
                detail = "关系确实被推动，但喜用支持或稳定条件没有同时到齐，适合沟通现实安排，不宜只凭感情热度定婚期。"
                tone = DirectForecastTone.MIXED
            }
            triggered -> {
                headline = "有婚恋线索，尚未形成结婚窗口"
                detail = "当前时间层带来了配偶星或关系线索，但夫妻宫、配偶星与支持条件没有形成完整组合。"
                tone = DirectForecastTone.MIXED
            }
            else -> {
                headline = "本层未形成结婚应期"
                detail = "原局感情基础不等于这一年或这个月会结婚，当前没有新增层直接引动。"
                tone = DirectForecastTone.QUIET
            }
        }
        return DirectForecast(EventTopic.MARRIAGE, headline, detail,
            reasons(report, relationshipGood.keys + relationshipRisk.keys + setOf("layer-trigger", "theme-present")),
            tone, good, risk, triggered, marriageWindow, marriageTiming)
    }

    private fun wealthGoodDetail(ids: Set<String>): String = when {
        "output-wealth" in ids -> "食伤生财并且日主有承接能力，更适合靠专业能力、作品、业务或项目变现；落实合同与回款比冒险投机更重要。"
        "resource-peer-help" in ids -> "印比补足了承接财星的能力，工作收入、合作资源或已有业务更容易转成实际进账。"
        "carrying-supported" in ids -> "财星被引动且日主有任财基础，适合主动争取收入、订单、回款和可落袋的机会。"
        else -> "当前财星得到喜用或运势环境支持，适合把明确机会转成实际收入。"
    }

    private fun wealthRiskDetail(ids: Set<String>): String = when {
        "peer-contend" in ids -> "比劫争财明显，容易遇到竞争、分利、借钱、人情支出或合伙账目问题；先把分账和回款写清楚。"
        "carrying-weak" in ids -> "财星来了但日主承接偏吃力，容易为了赚钱扩大投入、透支精力或形成现金流压力。"
        "star-change" in ids -> "财星所在位置受冲刑害破，收入、项目或资金安排容易突然变化，宜留备用金。"
        "vault-trigger" in ids -> "财库被引动只代表钱财会动，不等于开库发财；要防大额支出、资金被占或错误投资。"
        else -> "当前财星带忌或上层财运环境有压力，宜保守安排支出、投资、借贷与担保。"
    }

    private fun careerGoodDetail(ids: Set<String>): String = when {
        "official-resource-chain" in ids -> "官印相生被当前时间层带动，较适合争取职位、职级、编制、资格认证或管理责任；实际结果仍要看现实考核。"
        "output-controls-killing" in ids -> "七杀压力出现，但食伤也能制杀，更适合靠专业能力、业绩和解决难题来获得认可。"
        "official-supported" in ids -> "官杀被引动且日主有承接条件，适合主动承担职责、参与竞聘或争取更明确的岗位。"
        else -> "当前官杀得到喜用或大运环境支持，职位与工作发展机会值得主动把握。"
    }

    private fun careerRiskDetail(ids: Set<String>): String = when {
        "hurting-official" in ids -> "伤官见官较明显，容易与上级、制度、流程或考核标准发生摩擦；表达意见时要留证据、讲方法。"
        "official-pressure" in ids -> "官杀带来职责和考核，但日主承压条件不足，容易任务加重却未必同步得到职位收益。"
        "star-change" in ids -> "官杀所在位置受冲刑害破，岗位、团队、职责或管理关系可能变化，重要安排宜留备选方案。"
        else -> "当前官杀带忌或上层官运环境有压力，宜先稳住工作质量和规则关系，不宜只追求职位变化。"
    }

    private fun ids(report: EventReport): Set<String> = report.triggeredRules.map { it.ruleId.substringAfterLast(':') }.toSet()

    private fun priority(ids: Set<String>, weights: Map<String, Int>): Int = weights.entries.sumOf { (id, weight) -> if (id in ids) weight else 0 }

    private fun layerTriggerEvidence(report: EventReport, layer: EventLayer): List<String> {
        val label = when (layer) {
            EventLayer.YEAR -> "流年"
            EventLayer.MONTH -> "流月"
            EventLayer.DECADE -> "大运"
            EventLayer.NATAL -> return emptyList()
        }
        return report.triggeredRules.filter { it.ruleId.substringAfterLast(':') == "layer-trigger" }
            .flatMap { it.evidence }.filter { it.contains(label) }
    }

    private fun reasons(report: EventReport, relevant: Set<String>): List<String> = EventNarrator.read(report).reasons
        .filter { explanation -> explanation.ruleIds.any { it.substringAfterLast(':') in relevant } }
        .flatMap { explanation -> listOf(explanation.text) + explanation.sources.take(1).map { "命盘依据：$it" } }
        .distinct().take(6)
}
