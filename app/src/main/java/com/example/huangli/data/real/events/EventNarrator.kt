package com.example.huangli.data.real.events

import com.example.huangli.domain.model.*

data class EventExplanation(
    val ruleIds: List<String>,
    val text: String,
    val sources: List<String>,
)

data class EventReading(
    val headline: String,
    val opportunities: List<EventExplanation>,
    val cautions: List<EventExplanation>,
    val reasons: List<EventExplanation>,
)

/** 只解释已经命中的规则。分数留在计算与存档层，不把分数冒充收入或感情事实。 */
object EventNarrator {
    private val opportunityOrder = listOf(
        "official-resource-chain", "official-supported", "output-controls-killing",
        "output-wealth", "resource-peer-help", "theme-favorable", "peach-favorable", "palace-favorable",
        "carrying-supported", "timing-overlap", "palace-combine", "peach-present", "expression",
        "environment-support", "layer-trigger", "theme-exposed", "theme-rooted", "theme-present", "star-combine", "group-trigger",
    )
    private val cautionOrder = listOf(
        "official-pressure", "hurting-official",
        "carrying-weak", "peer-contend", "complex-relationship", "palace-change", "theme-adverse",
        "peach-adverse", "palace-adverse", "star-change", "vault-trigger", "repeat-trigger", "environment-pressure",
    )

    fun headline(report: EventReport): String {
        val topic = report.eventType
        fun words(wealth: String, career: String, romance: String, marriage: String) = when (topic) {
            EventTopic.WEALTH -> wealth
            EventTopic.CAREER -> career
            EventTopic.ROMANCE -> romance
            EventTopic.MARRIAGE -> marriage
        }
        return when {
            report.stabilityScore < EventRuleConfig.lowStability -> words(
                "钱财有起伏，守财要留心", "工作与职位变化较多，先稳住节奏", "感情机会不稳，先看清关系", "关系容易有变化，相处要多用心")
            report.qualityScore <= 100 - EventRuleConfig.highScore -> words(
                "赚钱有压力，机会要分清", "职责压力偏重，晋升机会要谨慎看", "有感情线索，但未必合适", "关系推进有阻力，别急着定下来")
            report.qualityScore >= EventRuleConfig.highScore && report.activationScore >= EventRuleConfig.highActivation -> words(
                "赚钱机会较明显，也有承接条件", "职位发展机会较明显，也有承接条件", "感情机会较明显，相处条件也较好", "关系推进条件较好，可以多了解彼此")
            report.activationScore >= EventRuleConfig.highActivation -> words(
                "钱财上的事较多，机会和压力要分开看", "工作与职责被明显带动，机会和压力要分开看", "感情机会较多，还要看是否合适", "关系到了需要认真对待的阶段")
            report.qualityScore >= EventRuleConfig.highScore -> words(
                "赚钱条件有支持，但机会还不突出", "工作环境有支持，职位机会还不突出", "相处条件有支持，感情机会还不突出", "相处条件较好，推进信号还不突出")
            else -> words("财运暂时没有特别突出的变化", "官运暂时没有特别突出的变化", "桃花暂时没有特别突出的变化", "婚恋暂时没有特别突出的变化")
        }
    }

    fun read(report: EventReport): EventReading {
        // 交运年同一规则可能分段命中。文字合并去重，但保留各段来源，不能冒充全年同时成立。
        val explanations = report.triggeredRules.groupBy { it.ruleId.substringAfterLast(':') }.mapNotNull { (id, hits) ->
            val text = explain(id, report.eventType) ?: return@mapNotNull null
            id to EventExplanation(hits.map { it.ruleId }, text, hits.flatMap { hit ->
                val scope = hit.evidence.firstOrNull { it.contains("时间权重") }
                    ?.substringBefore("，时间权重")?.replace('T', ' ')
                val sources = hit.evidence.mapNotNull(::plainEvidence)
                if (scope == null) sources else sources.map { "$scope：$it" }
            }.distinct())
        }.toMap()
        return EventReading(
            headline(report), opportunityOrder.mapNotNull(explanations::get).take(2),
            cautionOrder.mapNotNull(explanations::get).take(2), explanations.values.toList(),
        )
    }

    /** 只处理引擎约定的依据格式；含未识别数字/公式的调试文本不回退到界面。 */
    fun plainEvidence(raw: String): String? {
        if (listOf("时间权重", "来源规则", "初始工程", "模板阈值", "综合指数", "财星有效力量").any(raw::contains)) return null
        val text = raw.substringBefore("，力量").substringBefore("，月令修正")
            .replace(Regex("（[+-]?\\d+(?:[.,]\\d+)?）"), "")
            .replace("；加权后", "；判断为")
            .trim()
        if (text.isBlank() || text.any(Char::isDigit) || listOf("×", "=", "+", "%", "阈值", "权重", "指数").any(text::contains)) return null
        return text
    }

    private fun explain(id: String, topic: EventTopic): String? {
        val wealth = topic == EventTopic.WEALTH
        val career = topic == EventTopic.CAREER
        val marriage = topic == EventTopic.MARRIAGE
        fun themed(wealthText: String, careerText: String, relationshipText: String) = when {
            wealth -> wealthText
            career -> careerText
            else -> relationshipText
        }
        return when (id) {
            "theme-present" -> themed("命盘里有财星，钱财这件事有线索，但不能只凭财星出现就说能赚到钱。", "命盘里有官杀，工作职责或职位变化有线索，但不能只凭官杀出现就说会升职。", "命盘里有配偶星，感情这件事有线索，但不能据此认定已经有对象。")
            "theme-exposed" -> themed("财星出现在天干，钱财方面的线索比较明显，最终能否留住钱还要看压力。", "官杀出现在天干，职位、考核或责任方面的事情更容易显现，是否有利还要看日主能否承担。", "配偶星出现在天干，感情方面的线索比较明显，还不能直接当成婚事。")
            "theme-rooted" -> themed("财星在地支藏干里也有根，钱财方面不是只有表面线索。", "官杀在地支藏干里有根，工作责任或规则压力不是只有表面线索。", "配偶星在地支藏干里有根，感情线索不只停留在表面。")
            "theme-favorable" -> themed("钱财方面有有利条件，赚钱机会比较值得留意。", "官杀五行得到当前喜用支持，职位发展或承担责任的条件较有利。", "感情方面有有利条件，进一步相处值得留意。")
            "theme-adverse" -> themed("钱财上的机会可能同时带来负担，事情多不等于收益好。", "官杀五行处在当前偏忌位置，工作责任增多时也容易形成压力。", "感情方面还有压力，出现机会不代表彼此合适。")
            "official-supported" -> "日主有能力承担官杀带来的职责，职位机会出现时较容易接得住。"
            "official-pressure" -> "官杀被引动，但日主承压条件不足，更像任务、考核或上级压力，不能直接当成升职。"
            "official-resource-chain" -> "官杀与印星形成相生线索，资历、学习、证书、制度支持或贵人帮助更可能转成职位助力。"
            "output-controls-killing" -> "食伤制杀，代表可以用专业能力、成果和解决问题的方式化解工作压力。"
            "hurting-official" -> "伤官与正官同时被引动，容易与规则、流程或上级意见发生摩擦，不等于一定失业。"
            "carrying-supported" -> "命盘有承接赚钱机会的条件，但有机会和真正赚到钱还要分开看。"
            "carrying-weak" -> "赚钱机会背后的负担偏重，容易有机会也有压力，不能只看有没有钱进来。"
            "resource-peer-help" -> "原本在钱财上比较吃力，当前命盘多了补充支持，承接机会的条件有所改善。"
            "output-wealth" -> "更值得留意靠能力和产出带来的赚钱机会，命盘也有承接这些机会的条件。"
            "peer-contend" -> "赚钱时可能遇到竞争或分利，不能只看赚了多少，还要看最后留下多少。"
            "palace-favorable" -> "代表伴侣关系的日支，对当前命盘较有利，相处和维持关系有一定支持。"
            "palace-adverse" -> "代表伴侣关系的日支，对当前命盘也有压力，相处是否舒服比推进得快更重要。"
            "palace-combine" -> if (marriage) "代表伴侣关系的日支被合，关系有被推动的迹象，但不能直接说会结婚。" else "代表伴侣关系的日支被合，感情有进一步接触的迹象，还要看双方是否合适。"
            "palace-change" -> "代表伴侣关系的日支受到冲、刑、害或破，相处方式可能需要调整；这不等于会分手或离婚。"
            "peach-present" -> if (marriage) "有桃花线索，但认识人、产生好感与走进婚姻是两回事。" else "有桃花线索，认识人和产生好感的机会值得留意，但还不能认定是合适对象。"
            "peach-favorable" -> "不只是有接触机会，相处条件也有支持，可以多了解彼此。"
            "peach-adverse" -> "感情机会里也夹着不利条件，热闹或心动未必适合长久相处。"
            "complex-relationship" -> "桃花线索有多处，或同时伴侣关系受到干扰，感情容易掺杂牵扯，先把关系弄清楚。"
            "expression" -> "当前有食伤带来的表达线索，社交和主动交流值得留意，但会聊天不等于关系就能稳定。"
            "star-combine" -> themed("财星所在的柱发生了合，钱财方面有被带动的迹象，先看具体机会。", "官杀所在的柱发生了合，职位、职责或合作关系有被带动的迹象。", "配偶星所在的柱发生了合，感情方面有被带动的迹象，不直接代表关系定下来。")
            "star-change" -> themed("财星所在的柱受到冲刑等干扰，钱财方面容易有变化，守财要多留心。", "官杀所在的柱受到冲刑等干扰，岗位、职责或与管理规则的关系容易变化。", "配偶星所在的柱受到冲刑等干扰，感情安排容易有变化，稳定性要多留心。")
            "vault-trigger" -> "财库受到冲刑等影响，钱财安排可能有变化；不能一看到动财库就解释成发财。"
            "repeat-trigger" -> themed("钱财相关的干支出现重叠或对冲，事情可能有反复，不宜只看一时顺不顺。", "官运相关的干支出现重叠或对冲，岗位、职责或考核方面容易反复。", "感情相关的干支出现重叠或对冲，关系中的事情可能反复，需要耐心看清。")
            "group-trigger" -> themed("与钱财有关的地支凑成三合或三会，钱财这件事被进一步带动，但不直接定好坏。", "与官运有关的地支凑成三合或三会，工作与职位主题被进一步带动，但不直接等于升职。", "与感情有关的地支凑成三合或三会，关系这件事被进一步带动，但不直接定结果。")
            "environment-support" -> themed("更长一层的运势背景对钱财有支持，当前机会不是完全孤立的。", "更长一层的大运背景对工作与职位有支持，当前机会不是完全孤立的。", "更长一层的运势背景对感情有支持，当前相处条件也得到一些帮助。")
            "environment-pressure" -> themed("更长一层的运势背景仍有钱财压力，眼前出现机会也不能忽略这一点。", "更长一层的大运背景仍有工作压力，眼前有机会也要看能否承担。", "更长一层的运势背景仍有感情压力，眼前出现机会也不代表问题已经消失。")
            "layer-trigger" -> themed("当前加入的大运、流年或流月带来了钱财线索，不只是重复看出生八字。", "当前加入的大运、流年或流月带来了官杀、印星或食伤线索，工作与职位主题被实际带动。", "当前加入的大运、流年或流月带来了感情线索，不只是重复看出生八字。")
            "timing-overlap" -> themed("大运、流年和流月都带动了钱财这件事，这个月值得重点留意；能否获利仍要分开看。", "大运、流年和流月都带动了工作与职位，这个月是官运重点应期，机会和压力仍要分开看。", "大运、流年和流月都带动了感情这件事，这个月值得重点留意；不能因此断定一定结婚。")
            // 基线、分段权重与综合公式只保存到内部档案，不作为用户的生活结论。
            else -> null
        }
    }
}
