package com.example.huangli.data.real

/** 八字规则引擎的纯数据配置。算法不得在代码分支中散落权重。 */
internal object BaziRuleConfig {
    data class StemMeta(val element: String, val yang: Boolean)
    data class HiddenQi(val stem: String, val qi: String)
    data class BranchMeta(val element: String, val hidden: List<HiddenQi>)

    val stems = mapOf(
        "甲" to StemMeta("木", true), "乙" to StemMeta("木", false),
        "丙" to StemMeta("火", true), "丁" to StemMeta("火", false),
        "戊" to StemMeta("土", true), "己" to StemMeta("土", false),
        "庚" to StemMeta("金", true), "辛" to StemMeta("金", false),
        "壬" to StemMeta("水", true), "癸" to StemMeta("水", false),
    )

    val branches = mapOf(
        "子" to BranchMeta("水", hidden("癸")),
        "丑" to BranchMeta("土", hidden("己", "癸", "辛")),
        "寅" to BranchMeta("木", hidden("甲", "丙", "戊")),
        "卯" to BranchMeta("木", hidden("乙")),
        "辰" to BranchMeta("土", hidden("戊", "乙", "癸")),
        "巳" to BranchMeta("火", hidden("丙", "戊", "庚")),
        "午" to BranchMeta("火", hidden("丁", "己")),
        "未" to BranchMeta("土", hidden("己", "丁", "乙")),
        "申" to BranchMeta("金", hidden("庚", "壬", "戊")),
        "酉" to BranchMeta("金", hidden("辛")),
        "戌" to BranchMeta("土", hidden("戊", "辛", "丁")),
        "亥" to BranchMeta("水", hidden("壬", "甲")),
    )

    val generates = mapOf("木" to "火", "火" to "土", "土" to "金", "金" to "水", "水" to "木")
    val controls = mapOf("木" to "土", "土" to "水", "水" to "火", "火" to "金", "金" to "木")

    val hiddenQiWeights = mapOf("本气" to 1.00, "中气" to 0.60, "余气" to 0.30)
    val branchPositionWeights = listOf(0.90, 2.00, 1.30, 1.00)
    val stemPositionWeights = mapOf(0 to 0.90, 1 to 1.20, 3 to 1.00)

    /** 比劫、印、食伤、财、官杀相对日主的工程权重。 */
    val roleEffects = mapOf(
        RoleGroup.PEER to 1.00,
        RoleGroup.RESOURCE to 0.85,
        RoleGroup.OUTPUT to -0.75,
        RoleGroup.WEALTH to -0.85,
        RoleGroup.OFFICER to -1.00,
    )

    /** 月令额外权重，先于普通干支力量参与判断。 */
    val monthCommandEffects = mapOf(
        RoleGroup.PEER to 1.25,
        RoleGroup.RESOURCE to 1.10,
        RoleGroup.OUTPUT to -1.10,
        RoleGroup.WEALTH to -1.15,
        RoleGroup.OFFICER to -1.30,
    )

    val relationFactors = mapOf(
        "冲" to 0.70,
        "刑" to 0.82,
        "害" to 0.88,
        "破" to 0.90,
    )
    const val minimumBranchFactor = 0.55
    const val strongRootThreshold = 0.75
    const val deDiRootThreshold = 0.75
    const val deZhuStemThreshold = 0.85

    /** 六档旺衰边界，按有符号力量指数从高到低排列。 */
    val strengthThresholds = mapOf(
        "身强" to 0.50,
        "身偏强" to 0.18,
        "中和" to -0.18,
        "身偏弱" to -0.50,
        "身弱" to -0.72,
    )

    val simulationWeights = mapOf(
        "扶抑" to 0.45,
        "调候" to 0.25,
        "通关" to 0.15,
        "格局" to 0.15,
    )
    const val simulatedElementPower = 1.40
    const val overloadShare = 0.34
    const val overloadPenalty = 12.0
    const val patternBreakPenalty = 9.0

    private fun hidden(vararg stems: String): List<HiddenQi> {
        val qi = listOf("本气", "中气", "余气")
        return stems.mapIndexed { index, stem -> HiddenQi(stem, qi[index]) }
    }
}

internal enum class RoleGroup(val displayName: String) {
    PEER("比劫"),
    RESOURCE("印"),
    OUTPUT("食伤"),
    WEALTH("财"),
    OFFICER("官杀"),
}
