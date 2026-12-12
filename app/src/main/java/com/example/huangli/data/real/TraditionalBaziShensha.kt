package com.example.huangli.data.real

import com.example.huangli.domain.model.BaziEncyclopedia
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziShensha
import com.example.huangli.domain.model.ShenshaNature
import com.tyme.sixtycycle.SixtyCycle

/** 四柱神煞 common-v3：在 common-v2 吉神基础上补齐常用中性神煞与凶煞。 */
internal object TraditionalBaziShensha {
    const val VERSION = "3.1.0"

    val SUPPORTED_NAMES = TraditionalAuspiciousShensha.SUPPORTED_NAMES + listOf(
        "魁罡", "驿马", "华盖", "金神", "五鬼", "天赦", "流霞", "红艳",
        "天罗", "地网", "羊刃", "飞刃", "血刃", "八专", "九丑", "劫煞",
        "灾煞", "元辰", "空亡", "童子", "孤辰", "寡宿", "亡神", "十恶大败",
        "桃花", "孤鸾", "阴差阳错", "四废", "丧门", "吊客", "披麻", "十灵",
    )

    fun matches(
        context: ShenshaContext,
        cycles: List<SixtyCycle>,
        targetIndex: Int,
        gender: BaziGender,
    ): List<BaziShensha> = buildList {
        val target = cycles[targetIndex]
        val pillar = target.name
        val stem = target.heavenStem.name
        val branch = target.earthBranch.name
        val dayPillar = cycles[2].name
        val hourPillar = cycles[3].name
        val dayVoid = cycles[2].extraEarthBranches.map { it.name }
        val yearVoid = cycles[0].extraEarthBranches.map { it.name }

        TraditionalAuspiciousShensha.matches(
            context = context,
            targetStem = stem,
            targetBranch = branch,
            targetPillar = pillar,
            targetIndex = targetIndex,
        ).forEach { match ->
            add(BaziShensha(match.name, match.meaning, match.evidence, ShenshaNature.AUSPICIOUS))
        }

        addIf("魁罡", targetIndex == 2 && dayPillar in KUI_GANG, "日柱为$dayPillar。")
        addIf("驿马", (targetIndex != 2 && YI_MA[context.dayBranch] == branch) || (targetIndex != 0 && YI_MA[context.yearBranch] == branch), "以年支、日支查本柱地支$branch。")
        addIf("华盖", (targetIndex != 2 && HUA_GAI[context.dayBranch] == branch) || (targetIndex != 0 && HUA_GAI[context.yearBranch] == branch), "以年支、日支查本柱地支$branch。")
        addIf("金神", (targetIndex == 2 && dayPillar in JIN_SHEN) || (targetIndex == 3 && hourPillar in JIN_SHEN), "日柱或时柱为$pillar。")
        addIf("五鬼", targetIndex != 1 && WU_GUI[context.monthBranch] == branch, "月支${context.monthBranch}查本柱地支$branch。")
        addIf("天赦", targetIndex == 2 && isTianShe(context.monthBranch, dayPillar), "按出生节令季节查日柱$dayPillar。")
        addIf("流霞", LIU_XIA[context.dayStem] == branch, "日干${context.dayStem}查本柱地支$branch。")
        addIf("红艳", HONG_YAN[context.dayStem] == branch, "日干${context.dayStem}查本柱地支$branch。")
        addIf("天罗", (targetIndex != 2 && isPair(context.dayBranch, branch, "戌", "亥")) || (targetIndex != 0 && isPair(context.yearBranch, branch, "戌", "亥")), "以年支、日支查戌亥相见。")
        addIf("地网", (targetIndex != 2 && isPair(context.dayBranch, branch, "辰", "巳")) || (targetIndex != 0 && isPair(context.yearBranch, branch, "辰", "巳")), "以年支、日支查辰巳相见。")
        addIf("羊刃", YANG_REN[context.dayStem] == branch, "日干${context.dayStem}查本柱地支$branch。")
        addIf("飞刃", FEI_REN[context.dayStem] == branch, "日干${context.dayStem}查羊刃对冲之支$branch。")
        addIf("血刃", XUE_REN[context.monthBranch] == branch, "月支${context.monthBranch}查本柱地支$branch。")
        addIf("八专", targetIndex == 2 && dayPillar in BA_ZHUAN, "日柱为$dayPillar。")
        addIf("九丑", targetIndex == 2 && dayPillar in JIU_CHOU, "日柱为$dayPillar。")
        addIf("劫煞", JIE_SHA[context.dayBranch] == branch || JIE_SHA[context.yearBranch] == branch, "以年支、日支查本柱地支$branch。")
        addIf("灾煞", ZAI_SHA[context.yearBranch] == branch, "年支${context.yearBranch}查本柱地支$branch。")
        val yangYear = context.yearStem in "甲丙戊庚壬"
        val forwardGroup = (gender == BaziGender.MALE) == yangYear
        addIf("元辰", targetIndex != 0 && YUAN_CHEN.getValue(forwardGroup)[context.yearBranch] == branch, "按年支、年干阴阳及性别查本柱地支$branch。")
        addIf("空亡", (targetIndex != 2 && branch in dayVoid) || (targetIndex != 0 && branch in yearVoid), "按年柱与日柱所在旬的空亡查本柱地支$branch。")
        addIf("童子", targetIndex in 2..3 && isTongZi(context.monthBranch, context.yearNaYinElement, branch), "按月令与年柱纳音五行查日支或时支$branch。")
        addIf("孤辰", targetIndex != 0 && GU_CHEN[context.yearBranch] == branch, "年支${context.yearBranch}查本柱地支$branch。")
        addIf("寡宿", targetIndex != 0 && GUA_SU[context.yearBranch] == branch, "年支${context.yearBranch}查本柱地支$branch。")
        addIf("亡神", (targetIndex != 2 && WANG_SHEN[context.dayBranch] == branch) || (targetIndex != 0 && WANG_SHEN[context.yearBranch] == branch), "以年支、日支查本柱地支$branch。")
        addIf("十恶大败", targetIndex == 2 && dayPillar in SHI_E_DA_BAI, "日柱为$dayPillar。")
        addIf("桃花", TAO_HUA[context.dayBranch] == branch || TAO_HUA[context.yearBranch] == branch, "以年支、日支查本柱地支$branch。")
        addIf("孤鸾", targetIndex == 2 && dayPillar in GU_LUAN, "日柱为$dayPillar。")
        addIf("阴差阳错", targetIndex == 2 && dayPillar in YIN_YANG_CHA_CUO, "日柱为$dayPillar。")
        addIf("四废", targetIndex == 2 && isSiFei(context.monthBranch, dayPillar), "按出生节令季节查日柱$dayPillar。")
        addIf("丧门", targetIndex != 0 && SANG_MEN[context.yearBranch] == branch, "年支${context.yearBranch}查本柱地支$branch。")
        addIf("吊客", targetIndex != 0 && DIAO_KE[context.yearBranch] == branch, "年支${context.yearBranch}查本柱地支$branch。")
        addIf("披麻", targetIndex != 0 && PI_MA[context.yearBranch] == branch, "年支${context.yearBranch}查本柱地支$branch。")
        addIf("十灵", targetIndex == 2 && dayPillar in SHI_LING, "日柱为$dayPillar。")
    }.distinctBy { it.name }

    private fun MutableList<BaziShensha>.addIf(name: String, matched: Boolean, evidence: String) {
        if (matched) add(BaziShensha(name, BaziEncyclopedia.enrichShenshaMeaning(name, MEANINGS.getValue(name)), evidence, NATURES.getValue(name)))
    }

    private fun isPair(left: String, right: String, first: String, second: String) =
        (left == first && right == second) || (left == second && right == first)

    private fun isTianShe(month: String, dayPillar: String) = when (month) {
        "寅", "卯", "辰" -> dayPillar == "戊寅"
        "巳", "午", "未" -> dayPillar == "甲午"
        "申", "酉", "戌" -> dayPillar == "戊申"
        else -> dayPillar == "甲子"
    }

    private fun isSiFei(month: String, dayPillar: String) = when (month) {
        "寅", "卯", "辰" -> dayPillar in setOf("庚申", "辛酉")
        "巳", "午", "未" -> dayPillar in setOf("壬子", "癸亥")
        "申", "酉", "戌" -> dayPillar in setOf("甲寅", "乙卯")
        else -> dayPillar in setOf("丙午", "丁巳")
    }

    private fun isTongZi(month: String, element: String, branch: String): Boolean {
        val bySeason = if (month in setOf("寅", "卯", "辰", "申", "酉", "戌")) {
            branch in setOf("寅", "子")
        } else {
            branch in setOf("卯", "未", "辰")
        }
        val byNaYin = when (element) {
            "金", "木" -> branch in setOf("午", "卯")
            "水", "火" -> branch in setOf("酉", "戌")
            else -> branch in setOf("辰", "巳")
        }
        return bySeason || byNaYin
    }

    private fun groupMap(target: String, sources: String) = sources.associate { it.toString() to target }
    private fun offsetMap(targets: String) = "子丑寅卯辰巳午未申酉戌亥".map(Char::toString).zip(targets.map(Char::toString)).toMap()

    private val YI_MA = groupMap("寅", "申子辰") + groupMap("申", "寅午戌") + groupMap("亥", "巳酉丑") + groupMap("巳", "亥卯未")
    private val HUA_GAI = groupMap("辰", "申子辰") + groupMap("戌", "寅午戌") + groupMap("丑", "巳酉丑") + groupMap("未", "亥卯未")
    private val TAO_HUA = groupMap("酉", "申子辰") + groupMap("卯", "寅午戌") + groupMap("午", "巳酉丑") + groupMap("子", "亥卯未")
    private val JIE_SHA = groupMap("巳", "申子辰") + groupMap("亥", "寅午戌") + groupMap("寅", "巳酉丑") + groupMap("申", "亥卯未")
    private val ZAI_SHA = groupMap("午", "申子辰") + groupMap("子", "寅午戌") + groupMap("卯", "巳酉丑") + groupMap("酉", "亥卯未")
    private val WANG_SHEN = groupMap("亥", "申子辰") + groupMap("巳", "寅午戌") + groupMap("申", "巳酉丑") + groupMap("寅", "亥卯未")
    private val WU_GUI = offsetMap("辰巳午未申酉戌亥子丑寅卯")
    private val XUE_REN = offsetMap("午子丑未寅申卯酉辰戌巳亥")
    private val SANG_MEN = offsetMap("寅卯辰巳午未申酉戌亥子丑")
    private val DIAO_KE = offsetMap("戌亥子丑寅卯辰巳午未申酉")
    private val PI_MA = offsetMap("酉戌亥子丑寅卯辰巳午未申")
    private val GU_CHEN = groupMap("寅", "亥子丑") + groupMap("巳", "寅卯辰") + groupMap("申", "巳午未") + groupMap("亥", "申酉戌")
    private val GUA_SU = groupMap("戌", "亥子丑") + groupMap("丑", "寅卯辰") + groupMap("辰", "巳午未") + groupMap("未", "申酉戌")
    private val LIU_XIA = "甲乙丙丁戊己庚辛壬癸".map(Char::toString).zip("酉戌未申巳午辰卯亥寅".map(Char::toString)).toMap()
    private val HONG_YAN = "甲乙丙丁戊己庚辛壬癸".map(Char::toString).zip("午午寅未辰辰戌酉子申".map(Char::toString)).toMap()
    private val YANG_REN = "甲乙丙丁戊己庚辛壬癸".map(Char::toString).zip("卯寅午巳午巳酉申子亥".map(Char::toString)).toMap()
    private val FEI_REN = "甲乙丙丁戊己庚辛壬癸".map(Char::toString).zip("酉申子丑子丑卯辰午未".map(Char::toString)).toMap()
    private val YUAN_CHEN = mapOf(
        true to offsetMap("未申酉戌亥子丑寅卯辰巳午"),
        false to offsetMap("巳午未申酉戌亥子丑寅卯辰"),
    )
    private val KUI_GANG = setOf("壬辰", "庚戌", "庚辰", "戊戌")
    private val JIN_SHEN = setOf("乙丑", "己巳", "癸酉")
    private val BA_ZHUAN = setOf("甲寅", "乙卯", "丁未", "戊戌", "己未", "庚申", "辛酉", "癸丑")
    private val JIU_CHOU = setOf("丁酉", "戊子", "戊午", "己卯", "己酉", "辛卯", "辛酉", "壬子", "壬午")
    private val SHI_E_DA_BAI = setOf("甲辰", "乙巳", "壬申", "丙申", "丁亥", "庚辰", "戊戌", "癸亥", "辛巳", "己丑")
    private val GU_LUAN = setOf("乙巳", "丁巳", "辛亥", "戊申", "甲寅", "戊午", "壬子", "丙午")
    private val YIN_YANG_CHA_CUO = setOf("丙子", "丁丑", "戊寅", "辛卯", "壬辰", "癸巳", "丙午", "丁未", "戊申", "辛酉", "壬戌", "癸亥")
    private val SHI_LING = setOf("甲辰", "乙亥", "丙辰", "丁酉", "戊午", "庚戌", "庚寅", "辛亥", "壬寅", "癸未")

    private val NATURES = SUPPORTED_NAMES.associateWith { name ->
        when (name) {
            in TraditionalAuspiciousShensha.SUPPORTED_NAMES, "天赦", "十灵" -> ShenshaNature.AUSPICIOUS
            "魁罡", "驿马", "华盖", "金神", "红艳", "八专", "桃花" -> ShenshaNature.NEUTRAL
            else -> ShenshaNature.INAUSPICIOUS
        }
    }

    private val MEANINGS = mapOf(
        "魁罡" to "常取刚决、果断之象，也提醒留意过刚与急切。",
        "驿马" to "常取迁动、出行、环境变化与行动力之象。",
        "华盖" to "常取独立、审美、钻研及精神兴趣之象。",
        "金神" to "传统上取刚锐之象，须结合全局强弱判断。",
        "五鬼" to "传统上提醒留意误解、反复与人际暗耗。",
        "天赦" to "常取宽免、缓解和重新开始之象。",
        "流霞" to "传统上提醒留意血光、酒色与情绪冲动。",
        "红艳" to "常取吸引力与感情活跃之象，也提醒把握边界。",
        "天罗" to "传统上提醒留意受困、牵制和压力感。",
        "地网" to "传统上提醒留意阻滞、纠缠与行动受限。",
        "羊刃" to "常取刚强、竞争和执行力之象，也提醒避免冒进。",
        "飞刃" to "传统上提醒留意冲突、损伤和急躁风险。",
        "血刃" to "传统上提醒留意磕碰、手术或出血类风险。",
        "八专" to "常取专注、主见与情感浓度较高之象。",
        "九丑" to "传统上提醒留意感情、人际和名誉方面的困扰。",
        "劫煞" to "传统上提醒留意突发竞争、损耗和行动风险。",
        "灾煞" to "传统上提醒留意意外阻碍与环境变化。",
        "元辰" to "传统上提醒留意情绪低落、关系不和与判断偏差。",
        "空亡" to "常取落空、延迟或力量难以落实之象。",
        "童子" to "民俗神煞标签，常用于提示敏感、体弱或清高之象。",
        "孤辰" to "传统上取独立、疏离或不善表达之象。",
        "寡宿" to "传统上取内敛、独处与情感表达较少之象。",
        "亡神" to "常取心思深、反应快之象，也提醒分心与失误。",
        "十恶大败" to "传统上提醒留意财务管理、得失反复与基础不稳。",
        "桃花" to "常取人缘、审美与情感吸引力之象，本身不定吉凶。",
        "孤鸾" to "传统上提醒留意亲密关系中的疏离与磨合。",
        "阴差阳错" to "传统上提醒留意沟通错位、时机偏差与感情波折。",
        "四废" to "传统上提醒留意阶段性乏力、计划受阻与资源不足。",
        "丧门" to "传统上提醒留意家宅烦忧与情绪压力。",
        "吊客" to "传统上提醒留意探病、哀伤与家宅事务。",
        "披麻" to "传统上提醒留意亲族操心与家庭责任。",
        "十灵" to "常取灵敏、领悟、表达与学习能力之象。",
    )
}
