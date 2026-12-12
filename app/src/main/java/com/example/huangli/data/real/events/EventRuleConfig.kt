package com.example.huangli.data.real.events

import com.example.huangli.domain.model.*

/** 初始工程参数，未经统计校准；不是概率或古籍的原定分数。 */
internal object EventRuleConfig {
    const val VERSION = "life-events-0.5"
    val stemWeights = mapOf(EventLayer.DECADE to 0.90, EventLayer.YEAR to 0.70, EventLayer.MONTH to 0.50)
    val branchWeights = mapOf(EventLayer.DECADE to 1.10, EventLayer.YEAR to 0.85, EventLayer.MONTH to 0.65)
    val baseline = EventDelta(20.0, 50.0, 20.0, 65.0)
    val compositeWeights = listOf(0.20, 0.50, 0.30) // 激活、质量、稳定
    const val themePowerThreshold = 0.30
    const val strongShare = 0.24
    const val highScore = 65.0
    const val highActivation = 60.0
    const val lowStability = 40.0
    const val minimumWindowYears = 2
    val deltas = mapOf(
        "theme-present" to EventDelta(12.0, intensity = 8.0),
        "theme-exposed" to EventDelta(10.0, intensity = 6.0),
        "theme-rooted" to EventDelta(4.0, intensity = 4.0),
        "theme-favorable" to EventDelta(quality = 12.0, stability = 5.0),
        "theme-adverse" to EventDelta(quality = -12.0, stability = -5.0),
        "carrying-supported" to EventDelta(quality = 10.0, stability = 8.0),
        "carrying-weak" to EventDelta(quality = -12.0, stability = -8.0),
        "resource-peer-help" to EventDelta(quality = 8.0, stability = 4.0),
        "output-wealth" to EventDelta(5.0, 8.0, 5.0),
        "peer-contend" to EventDelta(6.0, -9.0, 8.0, -10.0),
        "official-supported" to EventDelta(quality = 10.0, stability = 6.0),
        "official-pressure" to EventDelta(quality = -11.0, intensity = 8.0, stability = -7.0),
        "official-resource-chain" to EventDelta(6.0, 10.0, 6.0, 6.0),
        "output-controls-killing" to EventDelta(6.0, 7.0, 7.0, 3.0),
        "hurting-official" to EventDelta(8.0, -10.0, 9.0, -9.0),
        "palace-combine" to EventDelta(15.0, intensity = 10.0),
        "palace-change" to EventDelta(18.0, intensity = 16.0, stability = -14.0),
        "palace-favorable" to EventDelta(quality = 8.0, stability = 4.0),
        "palace-adverse" to EventDelta(quality = -8.0, stability = -4.0),
        "star-combine" to EventDelta(8.0, intensity = 6.0),
        "star-change" to EventDelta(10.0, intensity = 10.0, stability = -8.0),
        "peach-present" to EventDelta(18.0, intensity = 10.0),
        "peach-favorable" to EventDelta(quality = 8.0),
        "peach-adverse" to EventDelta(quality = -8.0),
        "complex-relationship" to EventDelta(8.0, -6.0, 8.0, -10.0),
        "expression" to EventDelta(8.0, intensity = 6.0),
        "vault-trigger" to EventDelta(10.0, intensity = 10.0, stability = -5.0),
        "repeat-trigger" to EventDelta(8.0, intensity = 12.0, stability = -8.0),
        "group-trigger" to EventDelta(10.0, intensity = 8.0),
        "environment-support" to EventDelta(quality = 4.0, stability = 3.0),
        "environment-pressure" to EventDelta(quality = -4.0, stability = -3.0),
        "layer-trigger" to EventDelta(8.0, intensity = 5.0),
        "timing-overlap" to EventDelta(15.0, intensity = 12.0),
    )
    val wealthVault = mapOf("木" to "未", "火" to "戌", "土" to "戌", "金" to "丑", "水" to "辰")
    val peachByGroup = mapOf(setOf("申", "子", "辰") to "酉", setOf("寅", "午", "戌") to "卯", setOf("亥", "卯", "未") to "子", setOf("巳", "酉", "丑") to "午")
    val combines = setOf(setOf("子", "丑"), setOf("寅", "亥"), setOf("卯", "戌"), setOf("辰", "酉"), setOf("巳", "申"), setOf("午", "未"))
    val clashes = setOf(setOf("子", "午"), setOf("丑", "未"), setOf("寅", "申"), setOf("卯", "酉"), setOf("辰", "戌"), setOf("巳", "亥"))
    val harms = setOf(setOf("子", "未"), setOf("丑", "午"), setOf("寅", "巳"), setOf("卯", "辰"), setOf("申", "亥"), setOf("酉", "戌"))
    val breaks = setOf(setOf("子", "酉"), setOf("午", "卯"), setOf("巳", "申"), setOf("寅", "亥"), setOf("辰", "丑"), setOf("戌", "未"))
    val tripleCombines = listOf(setOf("申", "子", "辰"), setOf("亥", "卯", "未"), setOf("寅", "午", "戌"), setOf("巳", "酉", "丑"))
    val meetings = listOf(setOf("亥", "子", "丑"), setOf("寅", "卯", "辰"), setOf("巳", "午", "未"), setOf("申", "酉", "戌"))
    val punishments = listOf(setOf("寅", "巳", "申"), setOf("丑", "未", "戌"))
    val stemCombines = setOf(setOf("甲", "己"), setOf("乙", "庚"), setOf("丙", "辛"), setOf("丁", "壬"), setOf("戊", "癸"))
    val stemClashes = setOf(setOf("甲", "庚"), setOf("乙", "辛"), setOf("丙", "壬"), setOf("丁", "癸"))
    val disruptive = setOf("冲", "刑", "自刑", "三刑", "害", "破", "反吟")
    val combining = setOf("六合", "三合", "三会", "天干合")
    val metrics = mapOf(
        EventTopic.WEALTH to mapOf(
            "财富激活度" to mapOf("激活" to 1.0), "赚钱机会" to mapOf("激活" to 0.4, "质量" to 0.6),
            "正财指数" to mapOf("正财力量" to 0.2, "激活" to 0.3, "质量" to 0.5),
            "偏财指数" to mapOf("偏财力量" to 0.2, "激活" to 0.3, "质量" to 0.5),
            "守财能力" to mapOf("稳定" to 0.7, "质量" to 0.3), "支出压力" to mapOf("逆质量" to 0.5, "逆稳定" to 0.5),
            "财务波动" to mapOf("逆稳定" to 0.7, "强度" to 0.3), "综合财运" to mapOf("综合" to 1.0),
        ),
        EventTopic.CAREER to mapOf(
            "官运激活度" to mapOf("激活" to 1.0),
            "职位机会" to mapOf("激活" to 0.4, "质量" to 0.6),
            "正官助力" to mapOf("正官力量" to 0.2, "激活" to 0.3, "质量" to 0.5),
            "七杀压力" to mapOf("七杀力量" to 0.25, "逆质量" to 0.45, "强度" to 0.30),
            "工作稳定度" to mapOf("稳定" to 0.7, "质量" to 0.3),
            "综合官运" to mapOf("综合" to 1.0),
        ),
        EventTopic.ROMANCE to mapOf(
            "桃花激活度" to mapOf("激活" to 1.0), "社交吸引力" to mapOf("激活" to 0.6, "强度" to 0.4),
            "认识对象机会指数" to mapOf("激活" to 0.6, "质量" to 0.4), "正缘倾向" to mapOf("质量" to 0.7, "稳定" to 0.3),
            "复杂关系倾向" to mapOf("逆稳定" to 0.7, "强度" to 0.3), "关系稳定性" to mapOf("稳定" to 1.0),
        ),
        EventTopic.MARRIAGE to mapOf(
            "婚恋激活度" to mapOf("激活" to 1.0), "正缘倾向" to mapOf("质量" to 0.7, "稳定" to 0.3),
            "关系推进程度" to mapOf("激活" to 0.4, "质量" to 0.6), "婚姻质量" to mapOf("质量" to 1.0),
            "婚姻稳定度" to mapOf("稳定" to 1.0), "关系变化风险" to mapOf("逆稳定" to 0.7, "强度" to 0.3),
        ),
    )
}
