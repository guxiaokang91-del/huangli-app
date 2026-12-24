package com.example.huangli.data.real

import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.domain.model.AnnualFortune
import com.example.huangli.domain.model.BaziChart
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziPillar
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.DecadeFortunePeriod
import com.example.huangli.domain.model.DailyFortune
import com.example.huangli.domain.model.FortuneSelectionChart
import com.example.huangli.domain.model.HiddenStem
import com.example.huangli.domain.model.LuckCycle
import com.example.huangli.domain.model.MonthlyFortune
import com.tyme.eightchar.ChildLimit
import com.tyme.enums.Gender
import com.tyme.sixtycycle.HeavenStem
import com.tyme.sixtycycle.SixtyCycle
import com.tyme.sixtycycle.SixtyCycleYear
import com.tyme.solar.SolarTime
import java.time.LocalDate
import java.time.ZoneId
import com.example.huangli.data.real.events.EventRuleConfig

/** 精确到分钟的北京时间四柱、称骨、大运与流年计算。 */
class TymeBaziCalculator : BaziCalculator {
    override fun calculate(request: BaziRequest): BaziChart {
        require(request.zoneId == CHINA_ZONE) { "当前仅支持 Asia/Shanghai" }

        val date = request.birthDate
        val solarTime = SolarTime.fromYmdHms(
            date.year,
            date.monthValue,
            date.dayOfMonth,
            request.birthHour,
            request.birthMinute,
            0,
        )
        val lunarHour = solarTime.lunarHour
        val lunarDay = lunarHour.lunarDay
        val lunarMonth = lunarDay.lunarMonth
        val eightChar = solarTime.sixtyCycleHour.eightChar
        val cycles = listOf(eightChar.year, eightChar.month, eightChar.day, eightChar.hour)
        val titles = listOf("年柱", "月柱", "日柱", "时柱")
        val dayMaster = eightChar.day.heavenStem
        val context = ShenshaContext(
            yearStem = eightChar.year.heavenStem.name,
            yearBranch = eightChar.year.earthBranch.name,
            monthStem = eightChar.month.heavenStem.name,
            monthBranch = eightChar.month.earthBranch.name,
            dayStem = dayMaster.name,
            dayBranch = eightChar.day.earthBranch.name,
            hourStem = eightChar.hour.heavenStem.name,
            yearNaYinElement = eightChar.year.sound.name.takeLast(1),
        )
        val pillars = cycles.mapIndexed { index, cycle ->
            BaziPillar(
                title = titles[index],
                tenGod = if (index == 2) {
                    if (request.gender == BaziGender.MALE) "元男" else "元女"
                } else {
                    dayMaster.getTenStar(cycle.heavenStem).name
                },
                heavenlyStem = cycle.heavenStem.name,
                earthlyBranch = cycle.earthBranch.name,
                hiddenStems = cycle.earthBranch.hideHeavenStems.map { hidden ->
                    HiddenStem(hidden.heavenStem.name, dayMaster.getTenStar(hidden.heavenStem).name)
                },
                naYin = cycle.sound.name,
                voidBranches = cycle.extraEarthBranches.joinToString("") { it.name },
                shenSha = TraditionalBaziShensha.matches(context, cycles, index, request.gender),
            )
        }

        return BaziChart(
            request = request,
            lunarBirthText = "${lunarMonth.name}${lunarDay.name} · ${lunarHour.name}",
            pillars = pillars,
            dayMaster = dayMaster.name,
            fetalOrigin = eightChar.fetalOrigin.name,
            ownSign = eightChar.ownSign.name,
            bodySign = eightChar.bodySign.name,
            heavenlyStemNote = heavenlyStemRelations(cycles),
            earthlyBranchNote = earthlyBranchRelations(cycles),
            dayMasterProfile = BaziProfileAnalyzer.analyze(cycles, dayMaster),
            boneWeight = BoneWeightCalculator.calculate(solarTime, request.gender),
            luckCycle = calculateLuckCycle(
                solarTime = solarTime,
                gender = request.gender,
                dayMaster = dayMaster,
                context = context,
                natalCycles = cycles,
            ),
            traditionalNotices = TraditionalPersonalRuleEngine.natalPsychology(
                cycles.map { it.earthBranch.name },
            ),
        )
    }

    override fun calculateFortuneSelection(
        chart: BaziChart,
        decade: DecadeFortunePeriod,
        annual: AnnualFortune,
        monthIndex: Int,
        dayIndex: Int,
    ): FortuneSelectionChart {
        val natalCycles = chart.pillars.map { SixtyCycle.fromName(it.heavenlyStem + it.earthlyBranch) }
        val context = shenshaContext(natalCycles)
        val dayMaster = natalCycles[2].heavenStem
        val tymeMonths = SixtyCycleYear.fromYear(annual.year).months
        require(monthIndex in tymeMonths.indices) { "monthIndex must be between 0 and ${tymeMonths.lastIndex}" }

        val monthOptions = tymeMonths.map { month ->
            val days = month.days
            MonthlyFortune(
                pillar = month.sixtyCycle.name,
                startDate = days.first().solarDay.toLocalDate(),
                endDate = days.last().solarDay.toLocalDate(),
            )
        }
        val selectedTymeMonth = tymeMonths[monthIndex]
        val tymeDays = selectedTymeMonth.days
        require(dayIndex in tymeDays.indices) { "dayIndex must be between 0 and ${tymeDays.lastIndex}" }
        val dayOptions = tymeDays.map { day ->
            DailyFortune(day.solarDay.toLocalDate(), day.sixtyCycle.name)
        }
        val selectedMonth = monthOptions[monthIndex]
        val selectedDay = dayOptions[dayIndex]
        val monthCycle = selectedTymeMonth.sixtyCycle
        val dayCycle = tymeDays[dayIndex].sixtyCycle
        val decadeCycle = SixtyCycle.fromName(decade.pillar)
        val annualCycle = SixtyCycle.fromName(annual.pillar)
        val combinedCycles = natalCycles + decadeCycle + annualCycle + monthCycle + dayCycle
        val annualCycles = natalCycles + decadeCycle + annualCycle
        val annualStrength = BaziStrengthEngine.calculate(
            cycles = annualCycles,
            dayStem = dayMaster.name,
            branchWeights = BaziRuleConfig.branchPositionWeights + listOf(
                EventRuleConfig.branchWeights.getValue(com.example.huangli.domain.model.EventLayer.DECADE),
                EventRuleConfig.branchWeights.getValue(com.example.huangli.domain.model.EventLayer.YEAR),
            ),
            stemWeights = BaziRuleConfig.stemPositionWeights + mapOf(
                4 to EventRuleConfig.stemWeights.getValue(com.example.huangli.domain.model.EventLayer.DECADE),
                5 to EventRuleConfig.stemWeights.getValue(com.example.huangli.domain.model.EventLayer.YEAR),
            ),
            labels = listOf("年", "月", "日", "时", "大运", "流年"),
        ).result

        return FortuneSelectionChart(
            months = monthOptions,
            days = dayOptions,
            selectedMonth = selectedMonth,
            selectedDay = selectedDay,
            monthChartPillar = buildFortunePillar(
                title = "流月",
                cycle = monthCycle,
                dayMaster = dayMaster,
                context = context,
                natalCycles = natalCycles,
                gender = chart.request.gender,
            ),
            dayChartPillar = buildFortunePillar(
                title = "流日",
                cycle = dayCycle,
                dayMaster = dayMaster,
                context = context,
                natalCycles = natalCycles,
                gender = chart.request.gender,
            ),
            annualStrength = annualStrength,
            heavenlyStemNote = heavenlyStemRelations(combinedCycles, natalCycles.size),
            earthlyBranchNote = earthlyBranchRelations(combinedCycles, natalCycles.size),
        )
    }

    private fun calculateLuckCycle(
        solarTime: SolarTime,
        gender: BaziGender,
        dayMaster: HeavenStem,
        context: ShenshaContext,
        natalCycles: List<SixtyCycle>,
    ): LuckCycle {
        val childLimit = ChildLimit.fromSolarTime(
            solarTime,
            if (gender == BaziGender.MALE) Gender.MAN else Gender.WOMAN,
        )
        val first = childLimit.startDecadeFortune
        val decades = List(10) { index ->
            val decade = first.next(index)
            val decadeCycle = decade.sixtyCycle
            val startYear = decade.startSixtyCycleYear.year
            val decadePillar = buildFortunePillar(
                title = "大运",
                cycle = decadeCycle,
                dayMaster = dayMaster,
                context = context,
                natalCycles = natalCycles,
                gender = gender,
            )
            DecadeFortunePeriod(
                pillar = decadeCycle.name,
                startAge = decade.startAge,
                endAge = decade.endAge,
                startYear = startYear,
                endYear = decade.endSixtyCycleYear.year,
                chartPillar = decadePillar,
                heavenlyStemNote = heavenlyStemRelations(natalCycles + decadeCycle, natalCycles.size),
                earthlyBranchNote = earthlyBranchRelations(natalCycles + decadeCycle, natalCycles.size),
                annualFortunes = List(10) { offset ->
                    val year = decade.startSixtyCycleYear.next(offset)
                    val yearCycle = year.sixtyCycle
                    AnnualFortune(
                        year = year.year,
                        age = decade.startAge + offset,
                        pillar = yearCycle.name,
                        chartPillar = buildFortunePillar(
                            title = "流年",
                            cycle = yearCycle,
                            dayMaster = dayMaster,
                            context = context,
                            natalCycles = natalCycles,
                            gender = gender,
                        ),
                        heavenlyStemNote = heavenlyStemRelations(natalCycles + decadeCycle + yearCycle, natalCycles.size),
                        earthlyBranchNote = earthlyBranchRelations(natalCycles + decadeCycle + yearCycle, natalCycles.size),
                    )
                },
            )
        }
        val endTime = childLimit.endTime
        return LuckCycle(
            direction = if (childLimit.isForward) "顺排" else "逆排",
            startTimeText = "%04d年%02d月%02d日 %02d:%02d".format(
                endTime.year,
                endTime.month,
                endTime.day,
                endTime.hour,
                endTime.minute,
            ),
            childLimitText = buildList {
                if (childLimit.yearCount > 0) add("${childLimit.yearCount}年")
                if (childLimit.monthCount > 0) add("${childLimit.monthCount}个月")
                if (childLimit.dayCount > 0) add("${childLimit.dayCount}天")
                if (childLimit.hourCount > 0) add("${childLimit.hourCount}小时")
                if (childLimit.minuteCount > 0) add("${childLimit.minuteCount}分")
            }.joinToString("").ifBlank { "出生后即起运" },
            decades = decades,
        )
    }

    private fun buildFortunePillar(
        title: String,
        cycle: SixtyCycle,
        dayMaster: HeavenStem,
        context: ShenshaContext,
        natalCycles: List<SixtyCycle>,
        gender: BaziGender,
    ) = BaziPillar(
        title = title,
        tenGod = dayMaster.getTenStar(cycle.heavenStem).name,
        heavenlyStem = cycle.heavenStem.name,
        earthlyBranch = cycle.earthBranch.name,
        hiddenStems = cycle.earthBranch.hideHeavenStems.map { hidden ->
            HiddenStem(hidden.heavenStem.name, dayMaster.getTenStar(hidden.heavenStem).name)
        },
        naYin = cycle.sound.name,
        voidBranches = cycle.extraEarthBranches.joinToString("") { it.name },
        shenSha = TraditionalBaziShensha.matches(
            context = context,
            cycles = natalCycles + cycle,
            targetIndex = natalCycles.size,
            gender = gender,
        ),
    )

    private fun shenshaContext(cycles: List<SixtyCycle>) = ShenshaContext(
        yearStem = cycles[0].heavenStem.name,
        yearBranch = cycles[0].earthBranch.name,
        monthStem = cycles[1].heavenStem.name,
        monthBranch = cycles[1].earthBranch.name,
        dayStem = cycles[2].heavenStem.name,
        dayBranch = cycles[2].earthBranch.name,
        hourStem = cycles[3].heavenStem.name,
        yearNaYinElement = cycles[0].sound.name.takeLast(1),
    )

    private fun com.tyme.solar.SolarDay.toLocalDate() = LocalDate.of(year, month, day)

    private fun heavenlyStemRelations(cycles: List<SixtyCycle>, focusStart: Int = 0): String {
        val stems = cycles.map { it.heavenStem.name }
        val relations = mutableListOf<String>()
        for (left in stems.indices) {
            for (right in left + 1 until stems.size) {
                if (left < focusStart && right < focusStart) continue
                STEM_COMBINES[stems[left]]?.takeIf { it == stems[right] }?.let {
                    relations += "${stems[left]}${stems[right]}合"
                }
                STEM_COMBINES[stems[right]]?.takeIf { it == stems[left] }?.let {
                    relations += "${stems[right]}${stems[left]}合"
                }
                if (setOf(stems[left], stems[right]) in STEM_CLASHES) {
                    relations += "${stems[left]}${stems[right]}相冲"
                }
            }
        }
        return relations.distinct().ifEmpty { listOf("未见天干五合") }.joinToString("；")
    }

    private fun earthlyBranchRelations(cycles: List<SixtyCycle>, focusStart: Int = 0): String {
        val branches = cycles.map { it.earthBranch.name }
        val relations = mutableListOf<String>()
        for (left in branches.indices) {
            for (right in left + 1 until branches.size) {
                if (left < focusStart && right < focusStart) continue
                val pair = setOf(branches[left], branches[right])
                if (pair in SIX_COMBINES) relations += "${branches[left]}${branches[right]}六合"
                if (pair in SIX_CLASHES) relations += "${branches[left]}${branches[right]}相冲"
                if (pair in SIX_HARMS) relations += "${branches[left]}${branches[right]}相害"
                if (pair in SIX_BREAKS) relations += "${branches[left]}${branches[right]}相破"
                if (pair == setOf("子", "卯")) relations += "${branches[left]}${branches[right]}相刑"
                if (branches[left] == branches[right] && branches[left] in SELF_PUNISHMENTS) {
                    relations += "${branches[left]}${branches[right]}自刑"
                }
            }
        }
        val focusBranches = branches.drop(focusStart).toSet()
        THREE_COMBINES.filter { group -> group.all(branches::contains) }.forEach { group ->
            if (group.any(focusBranches::contains)) relations += "${group.joinToString("")}三合"
        }
        THREE_MEETINGS.filter { group -> group.all(branches::contains) }.forEach { group ->
            if (group.any(focusBranches::contains)) relations += "${group.joinToString("")}三会"
        }
        THREE_PUNISHMENTS.filter { group -> group.all(branches::contains) }.forEach { group ->
            if (group.any(focusBranches::contains)) relations += "${group.joinToString("")}三刑"
        }
        return relations.distinct().ifEmpty { listOf("未见明显合、冲、刑、害或破") }.joinToString("；")
    }

    private companion object {
        val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")
        val STEM_COMBINES = mapOf("甲" to "己", "乙" to "庚", "丙" to "辛", "丁" to "壬", "戊" to "癸")
        val STEM_CLASHES = setOf(setOf("甲", "庚"), setOf("乙", "辛"), setOf("丙", "壬"), setOf("丁", "癸"))
        val SIX_COMBINES = setOf(setOf("子", "丑"), setOf("寅", "亥"), setOf("卯", "戌"), setOf("辰", "酉"), setOf("巳", "申"), setOf("午", "未"))
        val SIX_CLASHES = setOf(setOf("子", "午"), setOf("丑", "未"), setOf("寅", "申"), setOf("卯", "酉"), setOf("辰", "戌"), setOf("巳", "亥"))
        val SIX_HARMS = setOf(setOf("子", "未"), setOf("丑", "午"), setOf("寅", "巳"), setOf("卯", "辰"), setOf("申", "亥"), setOf("酉", "戌"))
        val SIX_BREAKS = setOf(setOf("子", "酉"), setOf("午", "卯"), setOf("巳", "申"), setOf("寅", "亥"), setOf("辰", "丑"), setOf("戌", "未"))
        val THREE_COMBINES = listOf(setOf("申", "子", "辰"), setOf("亥", "卯", "未"), setOf("寅", "午", "戌"), setOf("巳", "酉", "丑"))
        val THREE_MEETINGS = listOf(setOf("亥", "子", "丑"), setOf("寅", "卯", "辰"), setOf("巳", "午", "未"), setOf("申", "酉", "戌"))
        val THREE_PUNISHMENTS = listOf(setOf("寅", "巳", "申"), setOf("丑", "戌", "未"))
        val SELF_PUNISHMENTS = setOf("辰", "午", "酉", "亥")
    }
}
