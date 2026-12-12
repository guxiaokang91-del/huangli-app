package com.example.huangli.data.real

import com.example.huangli.domain.model.BaziPattern
import com.example.huangli.domain.model.DayMasterProfile
import com.example.huangli.domain.model.DayMasterSpirit
import com.tyme.sixtycycle.HeavenStem
import com.tyme.sixtycycle.SixtyCycle

/** 以日干立极，汇总旺衰、月令格局及日主常用神煞。 */
internal object BaziProfileAnalyzer {
    fun analyze(cycles: List<SixtyCycle>, dayMaster: HeavenStem): DayMasterProfile {
        require(cycles.size == 4) { "四柱命盘必须包含年、月、日、时四柱" }
        val dayStem = dayMaster.name
        val monthBranch = cycles[1].earthBranch.name
        val pattern = calculatePattern(cycles, dayMaster)
        val strength = BaziStrengthEngine.calculate(cycles, dayStem)
        return DayMasterProfile(
            strength = strength.result,
            pattern = pattern,
            useGod = BaziUseGodEngine.analyze(cycles, dayStem, pattern, strength),
            luShen = branchSpirit(
                name = "禄神",
                targetBranches = listOf(LU_SHEN.getValue(dayStem)),
                cycles = cycles,
                checkAffliction = true,
                source = "日干$dayStem",
            ),
            wuGui = branchSpirit(
                name = "五鬼",
                targetBranches = listOf(WU_GUI.getValue(monthBranch)),
                cycles = cycles,
                checkAffliction = false,
                source = "月支$monthBranch",
            ),
            tianYi = tianYiSpirit(cycles),
            wenChang = branchSpirit(
                name = "文昌",
                targetBranches = listOf(WEN_CHANG.getValue(dayStem)),
                cycles = cycles,
                checkAffliction = false,
                source = "日干$dayStem",
            ),
        )
    }

    private fun calculatePattern(cycles: List<SixtyCycle>, dayMaster: HeavenStem): BaziPattern {
        val monthCycle = cycles[1]
        val hidden = monthCycle.earthBranch.hideHeavenStems.map { it.heavenStem }
        val visibleStems = listOf(
            Triple("月干", cycles[1].heavenStem, 0),
            Triple("年干", cycles[0].heavenStem, 1),
            Triple("时干", cycles[3].heavenStem, 2),
        )
        val exposedNames = visibleStems.map { it.second.name }.toSet()
        val exposedQi = hidden.withIndex().firstOrNull { (_, stem) ->
            stem.name in exposedNames && isFormalPatternGod(dayMaster.getTenStar(stem).name)
        }

        val formal = if (exposedQi != null) {
            val (qiIndex, stem) = exposedQi
            val positions = visibleStems.filter { it.second.name == stem.name }.joinToString("、") { it.first }
            val tenGod = normalizedTenGod(dayMaster.getTenStar(stem).name)
            BaziPattern(
                name = "${tenGod}格",
                basis = "月支${monthCycle.earthBranch.name}${QI_NAMES[qiIndex]}${stem.name}透于$positions",
            )
        } else {
            val candidates = visibleStems.filter { (_, stem) ->
                isFormalPatternGod(dayMaster.getTenStar(stem).name)
            }
            if (candidates.isEmpty()) {
                BaziPattern("无正八格", "月支藏干未透，月、年、时三干皆为比劫")
            } else {
                val selected = candidates.maxBy { (_, stem, priority) ->
                    visibleStemEnergy(cycles, stem.name) * 10 - priority
                }
                val tenGod = normalizedTenGod(dayMaster.getTenStar(selected.second).name)
                BaziPattern(
                    name = "${tenGod}格",
                    basis = "月支藏干未透，取三干中气势较强的${selected.first}${selected.second.name}",
                )
            }
        }

        val external = externalPatterns(cycles)
        return if (external.isEmpty()) {
            formal
        } else {
            BaziPattern(
                name = (external + formal.name).distinct().joinToString(" · "),
                basis = "外格命中${external.joinToString("、")}；正格：${formal.basis}",
            )
        }
    }

    private fun branchSpirit(
        name: String,
        targetBranches: List<String>,
        cycles: List<SixtyCycle>,
        checkAffliction: Boolean,
        source: String,
    ): DayMasterSpirit {
        val branches = cycles.map { it.earthBranch.name }
        val locations = targetBranches.flatMap { target ->
            branches.mapIndexedNotNull { index, branch ->
                if (branch == target) PILLAR_NAMES[index] else null
            }
        }
        val afflictions = if (checkAffliction) {
            targetBranches.flatMap { target -> afflictionsFor(target, branches) }.distinct()
        } else {
            emptyList()
        }
        val targets = targetBranches.joinToString("、")
        val locationText = if (locations.isEmpty()) "命局未见" else "落${locations.distinct().joinToString("、")}" 
        val safeText = when {
            !checkAffliction || locations.isEmpty() -> ""
            afflictions.isEmpty() -> "；未受刑冲破害"
            else -> "；${afflictions.joinToString("、")}"
        }
        return DayMasterSpirit(
            name = name,
            targetBranches = targetBranches,
            displayText = "$targets · $locationText（$source）$safeText",
            isAfflicted = afflictions.isNotEmpty(),
            afflictionText = afflictions.takeIf { it.isNotEmpty() }?.joinToString("、"),
        )
    }

    private fun tianYiSpirit(cycles: List<SixtyCycle>): DayMasterSpirit {
        val branches = cycles.map { it.earthBranch.name }
        val sources = listOf(
            "日干" to cycles[2].heavenStem.name,
            "年干" to cycles[0].heavenStem.name,
        )
        val targetBranches = sources.flatMap { (_, stem) -> TIAN_YI.getValue(stem) }.distinct()
        val sourceText = sources.joinToString("；") { (label, stem) ->
            val targets = TIAN_YI.getValue(stem).joinToString("、") { branch ->
                val locations = branchLocations(branch, branches)
                val location = locations.ifEmpty { listOf("未见") }.joinToString("/")
                "$branch（${ZODIAC.getValue(branch)}·$location）"
            }
            "$label$stem：$targets"
        }
        val afflictions = targetBranches.flatMap { target -> afflictionsFor(target, branches) }.distinct()
        val safeText = when {
            targetBranches.none(branches::contains) -> ""
            afflictions.isEmpty() -> "；未受刑冲破害"
            else -> "；${afflictions.joinToString("、")}"
        }
        return DayMasterSpirit(
            name = "天乙贵人",
            targetBranches = targetBranches,
            displayText = sourceText + safeText,
            isAfflicted = afflictions.isNotEmpty(),
            afflictionText = afflictions.takeIf { it.isNotEmpty() }?.joinToString("、"),
        )
    }

    private fun afflictionsFor(target: String, branches: List<String>): List<String> {
        val targetIndexes = branches.indices.filter { branches[it] == target }
        return buildList {
            targetIndexes.forEach { targetIndex ->
                branches.forEachIndexed { otherIndex, other ->
                    if (otherIndex == targetIndex) return@forEachIndexed
                    val pair = setOf(target, other)
                    buildList {
                        if (pair in SIX_CLASHES) add("相冲")
                        if (pair == setOf("子", "卯")) add("相刑")
                        if (target == other && target in SELF_PUNISHMENTS) add("自刑")
                        if (pair in SIX_BREAKS) add("相破")
                        if (pair in SIX_HARMS) add("相害")
                    }.forEach { relation ->
                        add("${PILLAR_NAMES[targetIndex]}$target 与${PILLAR_NAMES[otherIndex]}$other$relation")
                    }
                }
            }
            THREE_PUNISHMENTS.filter { group -> target in group && group.all(branches::contains) }.forEach { group ->
                add("命局${group.joinToString("")}三刑")
            }
        }.distinct()
    }

    private fun branchLocations(target: String, branches: List<String>) = branches.mapIndexedNotNull { index, branch ->
        if (branch == target) PILLAR_NAMES[index] else null
    }

    private fun normalizedTenGod(tenGod: String) = if (tenGod == "偏官") "七杀" else tenGod

    private fun isFormalPatternGod(tenGod: String) = tenGod !in setOf("比肩", "劫财")

    private fun visibleStemEnergy(cycles: List<SixtyCycle>, stem: String): Int {
        val element = STEM_ELEMENTS.getValue(stem)
        val visiblePower = listOf(cycles[0], cycles[1], cycles[3]).count {
            STEM_ELEMENTS.getValue(it.heavenStem.name) == element
        } * 10
        val rootPower = cycles.mapIndexed { cycleIndex, cycle ->
            val shares = HIDDEN_STEM_INTEGER_SHARES.getValue(cycle.earthBranch.hideHeavenStems.size)
            cycle.earthBranch.hideHeavenStems.mapIndexed { index, hidden ->
                if (STEM_ELEMENTS.getValue(hidden.heavenStem.name) == element) shares[index] else 0
            }.sum() * if (cycleIndex == 1) 3 else 1
        }.sum()
        return visiblePower + rootPower
    }

    private fun externalPatterns(cycles: List<SixtyCycle>): List<String> = buildList {
        val stems = cycles.map { it.heavenStem.name }
        val branches = cycles.map { it.earthBranch.name }
        val names = cycles.map { it.name }
        if (names.distinct().size == 1) {
            add("天元一气格")
        } else {
            if (stems.distinct().size == 1) add("天干一气格")
            if (branches.distinct().size == 1) add("地支一气格")
        }
        if (stems.windowed(3).any { window -> THREE_WONDERS.any { it == window.toSet() } }) {
            add("三奇贵人格")
        }
        if (names[2] + names[3] in LU_YUAN_EXCHANGES) add("禄元互换格")
        if (names[2] in DAY_NOBLE_PILLARS && !hasBranchAffliction(branches)) add("日贵格")
        if (stems.count { it == "庚" } >= 3) add("三庚格")
    }

    private fun hasBranchAffliction(branches: List<String>): Boolean {
        for (left in branches.indices) {
            for (right in left + 1 until branches.size) {
                val pair = setOf(branches[left], branches[right])
                if (pair in SIX_CLASHES || pair in SIX_HARMS || pair in SIX_BREAKS || pair == setOf("子", "卯")) return true
                if (branches[left] == branches[right] && branches[left] in SELF_PUNISHMENTS) return true
            }
        }
        return THREE_PUNISHMENTS.any { group -> group.all(branches::contains) }
    }

    private fun offsetMap(targets: String) = BRANCHES.map(Char::toString)
        .zip(targets.map(Char::toString))
        .toMap()

    private val HIDDEN_STEM_INTEGER_SHARES = mapOf(
        1 to listOf(10),
        2 to listOf(7, 3),
        3 to listOf(6, 3, 1),
    )
    private val QI_NAMES = listOf("本气", "中气", "余气")
    private val PILLAR_NAMES = listOf("年支", "月支", "日支", "时支")
    private const val BRANCHES = "子丑寅卯辰巳午未申酉戌亥"
    private val ZODIAC = BRANCHES.map(Char::toString)
        .zip("鼠牛虎兔龙蛇马羊猴鸡狗猪".map(Char::toString))
        .toMap()
    private val LU_SHEN = mapOf(
        "甲" to "寅", "乙" to "卯", "丙" to "巳", "丁" to "午", "戊" to "巳",
        "己" to "午", "庚" to "申", "辛" to "酉", "壬" to "亥", "癸" to "子",
    )
    private val TIAN_YI = mapOf(
        "甲" to listOf("丑", "未"), "戊" to listOf("丑", "未"), "庚" to listOf("丑", "未"),
        "乙" to listOf("子", "申"), "己" to listOf("子", "申"),
        "丙" to listOf("亥", "酉"), "丁" to listOf("亥", "酉"),
        "壬" to listOf("卯", "巳"), "癸" to listOf("卯", "巳"),
        "辛" to listOf("午", "寅"),
    )
    private val WEN_CHANG = mapOf(
        "甲" to "巳", "乙" to "午", "丙" to "申", "丁" to "酉", "戊" to "申",
        "己" to "酉", "庚" to "亥", "辛" to "子", "壬" to "寅", "癸" to "卯",
    )
    private val STEM_ELEMENTS = mapOf(
        "甲" to "木", "乙" to "木", "丙" to "火", "丁" to "火", "戊" to "土",
        "己" to "土", "庚" to "金", "辛" to "金", "壬" to "水", "癸" to "水",
    )
    private val WU_GUI = offsetMap("辰巳午未申酉戌亥子丑寅卯")
    private val SIX_CLASHES = setOf(
        setOf("子", "午"), setOf("丑", "未"), setOf("寅", "申"),
        setOf("卯", "酉"), setOf("辰", "戌"), setOf("巳", "亥"),
    )
    private val SIX_HARMS = setOf(
        setOf("子", "未"), setOf("丑", "午"), setOf("寅", "巳"),
        setOf("卯", "辰"), setOf("申", "亥"), setOf("酉", "戌"),
    )
    private val SIX_BREAKS = setOf(
        setOf("子", "酉"), setOf("午", "卯"), setOf("巳", "申"),
        setOf("寅", "亥"), setOf("辰", "丑"), setOf("戌", "未"),
    )
    private val THREE_PUNISHMENTS = listOf(setOf("寅", "巳", "申"), setOf("丑", "未", "戌"))
    private val SELF_PUNISHMENTS = setOf("辰", "午", "酉", "亥")
    private val THREE_WONDERS = listOf(setOf("乙", "丙", "丁"), setOf("甲", "戊", "庚"), setOf("辛", "壬", "癸"))
    private val LU_YUAN_EXCHANGES = setOf("戊申乙卯", "丁酉壬寅", "丙子癸巳", "庚子丁亥")
    private val DAY_NOBLE_PILLARS = setOf("丁酉", "丁亥", "庚午", "庚寅", "癸巳", "癸卯")
}
