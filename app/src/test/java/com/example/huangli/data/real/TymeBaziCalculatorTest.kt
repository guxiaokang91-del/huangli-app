package com.example.huangli.data.real

import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziRequest
import java.time.LocalDate
import java.time.ZoneId
import com.tyme.sixtycycle.SixtyCycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TymeBaziCalculatorTest {
    private val calculator = TymeBaziCalculator()

    @Test
    fun `chart contains four pillars bone weight and ten decades`() {
        val chart = calculator.calculate(
            BaziRequest(LocalDate.of(1990, 6, 15), 14, 0, BaziGender.MALE),
        )

        assertEquals(listOf("年柱", "月柱", "日柱", "时柱"), chart.pillars.map { it.title })
        assertTrue(chart.pillars.all { it.heavenlyStem.length == 1 && it.earthlyBranch.length == 1 })
        assertTrue(chart.pillars.all { it.hiddenStems.isNotEmpty() })
        assertTrue(chart.pillars.all { it.voidBranches.length == 2 })
        assertEquals("元男", chart.pillars[2].tenGod)
        assertEquals(chart.pillars[2].heavenlyStem, chart.dayMaster)
        assertTrue(chart.dayMasterProfile.strength.summary.isNotBlank())
        assertTrue(chart.dayMasterProfile.pattern.name.endsWith("格"))
        assertTrue(chart.dayMasterProfile.luShen.displayText.isNotBlank())
        assertTrue(chart.dayMasterProfile.tianYi.displayText.contains("（"))
        assertEquals(30, chart.boneWeight.totalQian)
        assertEquals("3两0钱", chart.boneWeight.displayWeight)
        assertEquals(4, chart.boneWeight.parts.size)
        assertFalse(chart.boneWeight.poem.isBlank())
        assertEquals(10, chart.luckCycle.decades.size)
        assertTrue(chart.luckCycle.decades.all { it.annualFortunes.size == 10 })
        assertTrue(chart.luckCycle.decades.all { decade ->
            decade.chartPillar.title == "大运" &&
                decade.chartPillar.heavenlyStem.length == 1 &&
                decade.chartPillar.earthlyBranch.length == 1 &&
                decade.heavenlyStemNote.isNotBlank() &&
                decade.earthlyBranchNote.isNotBlank()
        })
        assertTrue(chart.luckCycle.decades.flatMap { it.annualFortunes }.all { annual ->
            annual.chartPillar.title == "流年" &&
                annual.chartPillar.heavenlyStem.length == 1 &&
                annual.chartPillar.earthlyBranch.length == 1 &&
                annual.chartPillar.hiddenStems.isNotEmpty() &&
                annual.chartPillar.naYin.isNotBlank() &&
                annual.chartPillar.voidBranches.length == 2 &&
                annual.heavenlyStemNote.isNotBlank() &&
                annual.earthlyBranchNote.isNotBlank()
        })
    }

    @Test
    fun `exact time changes hour pillar at the double-hour boundary`() {
        val before = calculator.calculate(BaziRequest(LocalDate.of(2024, 6, 26), 12, 59, BaziGender.FEMALE))
        val after = calculator.calculate(BaziRequest(LocalDate.of(2024, 6, 26), 13, 0, BaziGender.FEMALE))

        assertEquals(
            before.pillars.take(3).map { it.heavenlyStem + it.earthlyBranch },
            after.pillars.take(3).map { it.heavenlyStem + it.earthlyBranch },
        )
        assertNotEquals(
            before.pillars[3].heavenlyStem + before.pillars[3].earthlyBranch,
            after.pillars[3].heavenlyStem + after.pillars[3].earthlyBranch,
        )
        assertEquals("元女", after.pillars[2].tenGod)
    }

    @Test
    fun `all precise clock hours map to the expected hour branch`() {
        val expected = listOf(
            0 to "子", 1 to "丑", 3 to "寅", 5 to "卯", 7 to "辰", 9 to "巳",
            11 to "午", 13 to "未", 15 to "申", 17 to "酉", 19 to "戌", 21 to "亥", 23 to "子",
        )
        expected.forEach { (hour, branch) ->
            val chart = calculator.calculate(BaziRequest(LocalDate.of(2024, 6, 26), hour, 30, BaziGender.MALE))
            assertEquals(branch, chart.pillars[3].earthlyBranch)
        }
    }

    @Test
    fun `year and month pillars cross the precise lichun instant`() {
        val before = calculator.calculate(BaziRequest(LocalDate.of(2024, 2, 4), 14, 0, BaziGender.MALE))
        val after = calculator.calculate(BaziRequest(LocalDate.of(2024, 2, 4), 18, 0, BaziGender.MALE))

        assertNotEquals(before.pillars[0].heavenlyStem + before.pillars[0].earthlyBranch, after.pillars[0].heavenlyStem + after.pillars[0].earthlyBranch)
        assertNotEquals(before.pillars[1].heavenlyStem + before.pillars[1].earthlyBranch, after.pillars[1].heavenlyStem + after.pillars[1].earthlyBranch)
        assertEquals(before.pillars[2].heavenlyStem + before.pillars[2].earthlyBranch, after.pillars[2].heavenlyStem + after.pillars[2].earthlyBranch)
    }

    @Test
    fun `bazi shensha catalogue contains 51 unique common entries`() {
        assertEquals(51, TraditionalBaziShensha.SUPPORTED_NAMES.size)
        assertEquals(51, TraditionalBaziShensha.SUPPORTED_NAMES.distinct().size)
        val chart = calculator.calculate(BaziRequest(LocalDate.of(1990, 6, 15), 14, 0, BaziGender.MALE))
        assertTrue(chart.pillars.flatMap { it.shenSha }.all { it.meaning.isNotBlank() && it.evidence.isNotBlank() })
    }

    @Test
    fun `year pillar uses year-specific target exclusions without losing day-source matches`() {
        val school = yearShensha("甲申", "丙寅", "戊子", "庚申")
        assertTrue("水命甲申年柱应命中学堂", school.any { it.name == "学堂" })

        val general = yearShensha("庚午", "甲申", "丙寅", "戊子")
        assertTrue("寅日支查午年支应命中将星", general.any { it.name == "将星" && it.evidence.startsWith("日支") })

        val noFalseKitchen = yearShensha("乙巳", "丁丑", "甲子", "丙寅")
        assertFalse("甲、乙干不应套用丙起的天厨表", noFalseKitchen.any { it.name == "天厨贵人" })
    }

    @Test
    fun `selected annual fortune exposes twelve solar-term months and complete daily charts`() {
        val chart = calculator.calculate(BaziRequest(LocalDate.of(1990, 6, 15), 14, 0, BaziGender.MALE))
        val decade = chart.luckCycle.decades.first()
        val annual = decade.annualFortunes.first()
        val selection = calculator.calculateFortuneSelection(chart, decade, annual, monthIndex = 0, dayIndex = 0)

        assertEquals(12, selection.months.size)
        assertEquals("寅", selection.monthChartPillar.earthlyBranch)
        assertTrue(selection.days.size in 29..32)
        assertEquals(selection.months.first(), selection.selectedMonth)
        assertEquals(selection.days.first(), selection.selectedDay)
        assertEquals("流月", selection.monthChartPillar.title)
        assertEquals("流日", selection.dayChartPillar.title)
        assertTrue(selection.monthChartPillar.hiddenStems.isNotEmpty())
        assertTrue(selection.dayChartPillar.hiddenStems.isNotEmpty())
        assertTrue(selection.annualStrength.summary.isNotBlank())
        assertTrue(selection.annualStrength.supportPercent in 0..100)
        assertTrue(selection.heavenlyStemNote.isNotBlank())
        assertTrue(selection.earthlyBranchNote.isNotBlank())
        selection.months.zipWithNext().forEach { (current, next) ->
            assertEquals(current.endDate.plusDays(1), next.startDate)
        }
        selection.days.zipWithNext().forEach { (current, next) ->
            assertEquals(current.date.plusDays(1), next.date)
            assertEquals(SixtyCycle.fromName(current.pillar).next(1).name, next.pillar)
        }
    }

    @Test
    fun `current fortune locator selects the exact jie month and civil day`() {
        val chart = calculator.calculate(BaziRequest(LocalDate.of(1982, 8, 23), 6, 0, BaziGender.MALE))
        val target = LocalDate.of(2026, 9, 6)
        val indices = FortuneSelectionLocator.locate(chart, calculator, target)
        val decade = chart.luckCycle.decades[indices.decadeIndex]
        val annual = decade.annualFortunes[indices.annualIndex]
        val selection = calculator.calculateFortuneSelection(chart, decade, annual, indices.monthIndex, indices.dayIndex)

        assertTrue(indices.exactDate)
        assertEquals(2026, annual.year)
        assertTrue(target >= selection.selectedMonth.startDate && target <= selection.selectedMonth.endDate)
        assertEquals(target, selection.selectedDay.date)
    }

    @Test
    fun `user supplied wu chart reports an auditable distance to balance`() {
        val chart = calculator.calculate(BaziRequest(LocalDate.of(1982, 8, 23), 6, 0, BaziGender.MALE))
        assertEquals(listOf("壬戌", "戊申", "戊寅", "乙卯"), chart.pillars.map { it.heavenlyStem + it.earthlyBranch })
        val strength = chart.dayMasterProfile.strength

        assertEquals(com.example.huangli.domain.model.DayMasterStrength.SLIGHTLY_WEAK, strength.level)
        assertEquals("补生扶力", strength.balanceDirection)
        assertEquals(1.34, strength.balanceEntryAmount, 0.01)
        assertEquals(3.46, strength.balanceCenterAmount, 0.01)
        assertEquals(13, strength.balanceEntryPercent)
        val target = BaziBalanceCalculator.toFifty(chart.dayMaster, chart.dayMasterProfile.useGod.comprehensiveUseGod, strength)
        assertEquals(50, target.targetSupportPercent)
        assertEquals(3.46, target.effectiveAmountToTarget, 0.01)
        assertEquals(4.07, requireNotNull(target.elementPowerToTarget), 0.01)
        val score = BaziBalanceCalculator.attributeScore(target)
        assertEquals(33, score.baseScore)
        assertEquals(2, score.recommendedCardCount)
    }

    @Test
    fun `gui chou decade and ding wei year are included in dynamic strength`() {
        val chart = calculator.calculate(BaziRequest(LocalDate.of(1982, 8, 23), 6, 0, BaziGender.MALE))
        val decade = chart.luckCycle.decades.first { it.pillar == "癸丑" }
        val annual = decade.annualFortunes.first { it.pillar == "丁未" }
        val dynamic = calculator.calculateFortuneSelection(chart, decade, annual, 0, 0).annualStrength

        println("GUI_CHOU_DING_WEI_DYNAMIC=$dynamic")
        assertNotEquals(chart.dayMasterProfile.strength.weightedIndex, dynamic.weightedIndex)
        assertTrue(dynamic.evidence.any { it.contains("大运干癸") })
        assertTrue(dynamic.evidence.any { it.contains("流年干丁") })
        assertTrue(dynamic.rootText.contains("大运支丑") && dynamic.rootText.contains("流年支未"))
        assertEquals(38, dynamic.supportPercent)
        val target = BaziBalanceCalculator.toFifty(chart.dayMaster, "火", dynamic)
        assertEquals(3.08, target.effectiveAmountToTarget, 0.01)
        assertEquals(3.63, requireNotNull(target.elementPowerToTarget), 0.01)
        val score = BaziBalanceCalculator.attributeScore(target)
        assertEquals(38, score.baseScore)
        assertEquals(2, score.recommendedCardCount)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unsupported bazi timezone is rejected`() {
        calculator.calculate(
            BaziRequest(LocalDate.of(2024, 6, 26), 12, 0, BaziGender.MALE, ZoneId.of("UTC")),
        )
    }

    private fun yearShensha(year: String, month: String, day: String, hour: String) =
        listOf(year, month, day, hour).map(SixtyCycle::fromName).let { cycles ->
            TraditionalBaziShensha.matches(
                context = ShenshaContext(
                    yearStem = cycles[0].heavenStem.name,
                    yearBranch = cycles[0].earthBranch.name,
                    monthStem = cycles[1].heavenStem.name,
                    monthBranch = cycles[1].earthBranch.name,
                    dayStem = cycles[2].heavenStem.name,
                    dayBranch = cycles[2].earthBranch.name,
                    hourStem = cycles[3].heavenStem.name,
                    yearNaYinElement = cycles[0].sound.name.takeLast(1),
                ),
                cycles = cycles,
                targetIndex = 0,
                gender = BaziGender.MALE,
            )
        }
}
