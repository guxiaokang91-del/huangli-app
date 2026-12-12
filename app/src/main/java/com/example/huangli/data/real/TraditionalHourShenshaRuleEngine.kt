package com.example.huangli.data.real

import com.example.huangli.domain.calculator.HourShenshaRuleEngine
import com.example.huangli.domain.model.AuspiciousSpiritMatch
import com.example.huangli.domain.model.BaziEncyclopedia
import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.model.HourAuspiciousSpirits
import com.example.huangli.domain.model.HourShenshaMetadata
import com.example.huangli.domain.model.HourShenshaResult

/** 以年、月、日三柱为基准，逐一检查候选时柱中的常用吉神。 */
class TraditionalHourShenshaRuleEngine : HourShenshaRuleEngine {
    override fun evaluate(facts: CalendarFacts): HourShenshaResult {
        val context = ShenshaContext(
            yearStem = facts.ganzhi.year.take(1),
            yearBranch = facts.ganzhi.year.drop(1).take(1),
            monthStem = facts.ganzhi.month.take(1),
            monthBranch = facts.monthBranch,
            dayStem = facts.ganzhi.day.take(1),
            dayBranch = facts.ganzhi.day.drop(1).take(1),
            hourStem = "",
            yearNaYinElement = facts.yearNaYinElement,
        )
        val matchedHours = facts.hourPillars.mapNotNull { hour ->
            val matches = TraditionalAuspiciousShensha.matches(
                context = context.copy(hourStem = hour.heavenlyStem),
                targetStem = hour.heavenlyStem,
                targetBranch = hour.earthlyBranch,
                targetPillar = hour.pillar,
                targetIndex = 3,
            )
            matches.takeIf { it.isNotEmpty() }?.let {
                HourAuspiciousSpirits(hour.hourLabel, hour.timeRange, hour.pillar, it)
            }
        }
        return HourShenshaResult(
            matchedHours = matchedHours,
            metadata = HourShenshaMetadata(
                ruleSetId = TraditionalAuspiciousShensha.RULE_SET_ID,
                version = TraditionalAuspiciousShensha.VERSION,
                basis = "以年干支、节令月柱、日干支查候选时柱；仅列命中的常用吉神。",
                caveat = "“全部”按本规则集收录的19类常用吉神定义；神煞没有公认封闭全集，天乙、天德、学堂、词馆等亦有流派差异。结果仅供传统文化参考。",
                supportedSpiritNames = TraditionalAuspiciousShensha.SUPPORTED_NAMES,
            ),
        )
    }
}

internal data class ShenshaContext(
    val yearStem: String,
    val yearBranch: String,
    val monthStem: String,
    val monthBranch: String,
    val dayStem: String,
    val dayBranch: String,
    val hourStem: String,
    val yearNaYinElement: String,
)

/**
 * 常用吉神规则集。规则表采用 common-v2 固定版本，避免把不同流派混成一个结果。
 * 中性或凶煞（桃花、华盖、驿马、羊刃等）不进入“吉神”列表。
 */
internal object TraditionalAuspiciousShensha {
    const val RULE_SET_ID = "common-auspicious-shensha-v2"
    const val VERSION = "2.1.0"

    val SUPPORTED_NAMES = listOf(
        "天乙贵人", "太极贵人", "天德贵人", "月德贵人", "天德合", "月德合",
        "德秀贵人", "福星贵人", "文昌贵人", "国印贵人", "金舆", "天厨贵人",
        "禄神", "天医", "学堂", "词馆", "将星", "红鸾", "天喜",
    )

    fun matches(
        context: ShenshaContext,
        targetStem: String,
        targetBranch: String,
        targetPillar: String,
        targetIndex: Int,
    ): List<AuspiciousSpiritMatch> = buildList {
        val stemSources = listOf("年干" to context.yearStem, "日干" to context.dayStem)

        stemSources.filter { (_, stem) -> targetBranch in TIAN_YI[stem].orEmpty() }.takeIf { it.isNotEmpty() }?.let { sources ->
            val evidence = sources.joinToString("；") { (source, stem) ->
                "$source$stem 查地支，贵人在${TIAN_YI.getValue(stem).joinToString("、")}"
            }
            add(match("天乙贵人", "常象征得人扶助、遇事较易得到调解或转圜。", "$evidence；本柱为$targetPillar。", "tianyi-year-day-stem"))
        }
        stemSources.firstOrNull { (_, stem) -> targetBranch in TAI_JI[stem].orEmpty() }?.let { (source, stem) ->
            add(match("太极贵人", "常象征悟性、钻研能力以及对文史哲理的兴趣。", "$source$stem 查地支，太极在${TAI_JI[stem]!!.joinToString("、")}；本柱为$targetPillar。", "taiji-year-day-stem"))
        }
        addTargetRule("天德贵人", TIAN_DE[context.monthBranch], targetStem, targetBranch, "节令月支${context.monthBranch}", targetPillar, "常象征德泽、宽和与缓解阻滞。", "tiande-solar-month-common")
        addStemRule("月德贵人", YUE_DE[context.monthBranch], targetStem, "节令月支${context.monthBranch}", targetPillar, "常象征和合、护持与减轻冲突。", "yuede-solar-month")
        addTargetRule("天德合", TIAN_DE_HE[context.monthBranch], targetStem, targetBranch, "节令月支${context.monthBranch}", targetPillar, "天德所合之位，传统上取其和合、缓和之意。", "tiandehe-solar-month-common")
        addStemRule("月德合", YUE_DE_HE[context.monthBranch], targetStem, "节令月支${context.monthBranch}", targetPillar, "月德所合之干，传统上取其和顺、协调之意。", "yuedehe-solar-month")

        if (matchesDeXiu(context)) {
            add(match("德秀贵人", "传统上象征品德与才华兼具，须结合全局天干组合判定。", "节令月支${context.monthBranch}与年、月、日、候选时干组合命中；本柱为$targetPillar。", "dexiu-full-stems"))
        }
        stemSources.firstOrNull { (_, stem) -> targetBranch in FU_XING[stem].orEmpty() }?.let { (source, stem) ->
            add(match("福星贵人", "常象征福气、安稳和较好的生活助缘。", "$source$stem 查地支，福星在${FU_XING[stem]!!.joinToString("、")}；本柱为$targetPillar。", "fuxing-year-day-stem"))
        }
        stemSources.firstOrNull { (_, stem) -> WEN_CHANG[stem] == targetBranch }?.let { (source, stem) ->
            add(match("文昌贵人", "常象征学习、表达、理解与文书方面的助力。", "$source$stem 查地支，文昌在${WEN_CHANG[stem]}；本柱为$targetPillar。", "wenchang-year-day-stem"))
        }
        stemSources.firstOrNull { (_, stem) -> GUO_YIN[stem] == targetBranch }?.let { (source, stem) ->
            add(match("国印贵人", "常象征守信、秩序、责任与管理事务的能力。", "$source$stem 查地支，国印在${GUO_YIN[stem]}；本柱为$targetPillar。", "guoyin-year-day-stem"))
        }
        stemSources.firstOrNull { (_, stem) -> JIN_YU[stem] == targetBranch }?.let { (source, stem) ->
            add(match("金舆", "常象征生活条件、出行便利与福厚之意。", "$source$stem 查地支，金舆在${JIN_YU[stem]}；本柱为$targetPillar。", "jinyu-year-day-stem"))
        }
        stemSources.firstOrNull { (_, stem) -> TIAN_CHU[stem] == targetBranch }?.let { (source, stem) ->
            add(match("天厨贵人", "常象征衣食、享用与照料方面的助缘。", "$source$stem 查地支，天厨在${TIAN_CHU[stem]}；本柱为$targetPillar。", "tianchu-year-day-stem"))
        }
        LU_SHEN[context.dayStem]?.takeIf { it == targetBranch }?.let {
            add(match("禄神", "常象征俸禄、资源、职业与自我根气。", "日干${context.dayStem}之禄在$it；本柱为$targetPillar。", "lushen-day-stem"))
        }
        if (targetIndex != 1) {
            TIAN_YI_MEDICAL[context.monthBranch]?.takeIf { it == targetBranch }?.let {
                add(match("天医", "传统上象征调养、医药与恢复方面的助缘。", "节令月支${context.monthBranch}查其余地支，天医在$it；本柱为$targetPillar。", "tianyi-medical-solar-month"))
            }
        }

        if (targetIndex != 2) {
            XUE_TANG[context.yearNaYinElement]?.takeIf { it == targetBranch }?.let {
                add(match("学堂", "常象征学习环境、求知与受教育方面的助力。", "年柱纳音五行${context.yearNaYinElement}，学堂在$it；本柱为$targetPillar。", "xuetang-year-nayin"))
            }
            CI_GUAN[context.yearNaYinElement]?.takeIf { it == targetBranch }?.let {
                add(match("词馆", "常象征文章、表达、名誉与文化技能。", "年柱纳音五行${context.yearNaYinElement}，词馆在$it；本柱为$targetPillar。", "ciguan-year-nayin"))
            }
        }
        val jiangXingSource = when {
            targetIndex != 2 && JIANG_XING[context.dayBranch] == targetBranch -> "日支" to context.dayBranch
            targetIndex != 0 && JIANG_XING[context.yearBranch] == targetBranch -> "年支" to context.yearBranch
            else -> null
        }
        jiangXingSource?.let { (source, branch) ->
            add(match("将星", "常象征组织、担当、执行与统领能力。", "$source$branch 查其余地支，将星在${JIANG_XING[branch]}；本柱为$targetPillar。", "jiangxing-year-day-branch"))
        }
        if (targetIndex != 0) {
            HONG_LUAN[context.yearBranch]?.takeIf { it == targetBranch }?.let {
                add(match("红鸾", "常象征喜庆、人缘与情感关系中的积极缘分。", "年支${context.yearBranch}查地支，红鸾在$it；本柱为$targetPillar。", "hongluan-year-branch"))
            }
            TIAN_XI[context.yearBranch]?.takeIf { it == targetBranch }?.let {
                add(match("天喜", "常象征喜事、庆贺与愉快的人际机缘。", "年支${context.yearBranch}查地支，天喜在$it；本柱为$targetPillar。", "tianxi-year-branch"))
            }
        }
    }.distinctBy { it.name }

    private fun MutableList<AuspiciousSpiritMatch>.addStemRule(name: String, expected: String?, targetStem: String, basis: String, pillar: String, meaning: String, ruleId: String) {
        if (expected != null && targetStem == expected) add(match(name, meaning, "$basis 查天干为$expected；本柱为$pillar。", ruleId))
    }

    private fun MutableList<AuspiciousSpiritMatch>.addTargetRule(name: String, expected: String?, targetStem: String, targetBranch: String, basis: String, pillar: String, meaning: String, ruleId: String) {
        if (expected != null && (targetStem == expected || targetBranch == expected)) add(match(name, meaning, "$basis 查干支为$expected；本柱为$pillar。", ruleId))
    }

    private fun match(name: String, meaning: String, evidence: String, ruleId: String) =
        AuspiciousSpiritMatch(name, BaziEncyclopedia.enrichShenshaMeaning(name, meaning), evidence, ruleId)

    private fun matchesDeXiu(context: ShenshaContext): Boolean {
        val stems = setOf(context.yearStem, context.monthStem, context.dayStem, context.hourStem)
        return when (context.monthBranch) {
            "寅", "午", "戌" -> stems.any { it in setOf("丙", "丁") } && setOf("戊", "癸").all(stems::contains)
            "申", "子", "辰" -> stems.any { it in setOf("壬", "癸", "戊", "己") } &&
                (setOf("丙", "辛").all(stems::contains) || setOf("甲", "己").all(stems::contains))
            "巳", "酉", "丑" -> stems.any { it in setOf("庚", "辛") } && setOf("乙", "庚").all(stems::contains)
            "亥", "卯", "未" -> stems.any { it in setOf("甲", "乙") } && setOf("丁", "壬").all(stems::contains)
            else -> false
        }
    }

    private val TIAN_YI = mapOf(
        "甲" to setOf("丑", "未"), "戊" to setOf("丑", "未"), "庚" to setOf("丑", "未"),
        "乙" to setOf("子", "申"), "己" to setOf("子", "申"),
        "丙" to setOf("亥", "酉"), "丁" to setOf("亥", "酉"),
        "壬" to setOf("巳", "卯"), "癸" to setOf("巳", "卯"), "辛" to setOf("午", "寅"),
    )
    private val TAI_JI = mapOf(
        "甲" to setOf("子", "午"), "乙" to setOf("子", "午"),
        "丙" to setOf("卯", "酉"), "丁" to setOf("卯", "酉"),
        "戊" to setOf("辰", "戌", "丑", "未"), "己" to setOf("辰", "戌", "丑", "未"),
        "庚" to setOf("寅", "亥"), "辛" to setOf("寅", "亥"),
        "壬" to setOf("巳", "申"), "癸" to setOf("巳", "申"),
    )
    private val TIAN_DE = zipMap("寅卯辰巳午未申酉戌亥子丑", listOf("丁", "申", "壬", "辛", "亥", "甲", "癸", "寅", "丙", "乙", "巳", "庚"))
    private val YUE_DE = groupedMap("丙", "寅午戌") + groupedMap("壬", "申子辰") + groupedMap("甲", "亥卯未") + groupedMap("庚", "巳酉丑")
    private val TIAN_DE_HE = zipMap("寅卯辰巳午未申酉戌亥子丑", listOf("壬", "巳", "丁", "丙", "寅", "己", "戊", "亥", "辛", "庚", "申", "乙"))
    private val YUE_DE_HE = groupedMap("辛", "寅午戌") + groupedMap("丁", "申子辰") + groupedMap("己", "亥卯未") + groupedMap("乙", "巳酉丑")
    private val FU_XING = mapOf("甲" to setOf("寅", "子"), "丙" to setOf("寅", "子"), "乙" to setOf("卯", "丑"), "癸" to setOf("卯", "丑"), "戊" to setOf("申"), "己" to setOf("未"), "丁" to setOf("亥"), "庚" to setOf("午"), "辛" to setOf("巳"), "壬" to setOf("辰"))
    private val WEN_CHANG = zipMap("甲乙丙丁戊己庚辛壬癸", listOf("巳", "午", "申", "酉", "申", "酉", "亥", "子", "寅", "卯"))
    private val GUO_YIN = zipMap("甲乙丙丁戊己庚辛壬癸", listOf("戌", "亥", "丑", "寅", "丑", "寅", "辰", "巳", "未", "申"))
    private val JIN_YU = zipMap("甲乙丙丁戊己庚辛壬癸", listOf("辰", "巳", "未", "申", "未", "申", "戌", "亥", "丑", "寅"))
    private val TIAN_CHU = zipMap("丙丁戊己庚辛壬癸", listOf("巳", "午", "申", "酉", "亥", "子", "寅", "卯"))
    private val LU_SHEN = zipMap("甲乙丙丁戊己庚辛壬癸", listOf("寅", "卯", "巳", "午", "巳", "午", "申", "酉", "亥", "子"))
    private val TIAN_YI_MEDICAL = zipMap("寅卯辰巳午未申酉戌亥子丑", listOf("丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥", "子"))
    private val XUE_TANG = mapOf("金" to "巳", "木" to "亥", "水" to "申", "土" to "申", "火" to "寅")
    private val CI_GUAN = mapOf("金" to "申", "木" to "寅", "水" to "亥", "土" to "亥", "火" to "巳")
    private val JIANG_XING = groupedMap("子", "申子辰") + groupedMap("午", "寅午戌") + groupedMap("酉", "巳酉丑") + groupedMap("卯", "亥卯未")
    private val HONG_LUAN = zipMap("子丑寅卯辰巳午未申酉戌亥", "卯寅丑子亥戌酉申未午巳辰".map(Char::toString))
    private val TIAN_XI = zipMap("子丑寅卯辰巳午未申酉戌亥", "酉申未午巳辰卯寅丑子亥戌".map(Char::toString))

    private fun zipMap(keys: String, values: List<String>): Map<String, String> =
        keys.map(Char::toString).zip(values).toMap()

    private fun groupedMap(value: String, keys: String): Map<String, String> =
        keys.associate { it.toString() to value }
}
