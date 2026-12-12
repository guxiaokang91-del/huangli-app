package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrength
import com.tyme.sixtycycle.SixtyCycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BaziProfileAnalyzerTest {
    @Test
    fun `day-stem spirit lookup covers all ten stems and tianyi shows zodiac`() {
        val dayCycles = mapOf(
            "甲" to "甲子", "乙" to "乙丑", "丙" to "丙寅", "丁" to "丁卯", "戊" to "戊辰",
            "己" to "己巳", "庚" to "庚午", "辛" to "辛未", "壬" to "壬申", "癸" to "癸酉",
        )
        val expectedLu = "寅卯巳午巳午申酉亥子"
        val expectedTianYi = listOf("丑未", "子申", "亥酉", "亥酉", "丑未", "子申", "丑未", "午寅", "卯巳", "卯巳")

        dayCycles.entries.forEachIndexed { index, (_, dayCycleName) ->
            val dayCycle = SixtyCycle.fromName(dayCycleName)
            val cycles = cycles(dayCycleName, "辛卯", dayCycleName, "己亥")
            val profile = BaziProfileAnalyzer.analyze(cycles, dayCycle.heavenStem)
            assertEquals(expectedLu[index].toString(), profile.luShen.targetBranches.single())
            assertEquals(expectedTianYi[index].map(Char::toString), profile.tianYi.targetBranches)
            profile.tianYi.targetBranches.forEach { branch ->
                assertTrue(profile.tianYi.displayText.contains("$branch（${zodiac(branch)}·"))
            }
        }
    }

    @Test
    fun `lu and tianyi turn afflicted when their actual branch is punished or harmed`() {
        val cycles = cycles("甲寅", "己巳", "甲子", "辛未")
        val profile = BaziProfileAnalyzer.analyze(cycles, cycles[2].heavenStem)

        assertTrue(profile.luShen.isAfflicted)
        assertTrue(profile.luShen.afflictionText.orEmpty().contains("年支寅"))
        assertTrue(profile.luShen.afflictionText.orEmpty().contains("相害"))
        assertTrue(profile.tianYi.isAfflicted)
        assertTrue(profile.tianYi.afflictionText.orEmpty().contains("时支未"))
        assertTrue(profile.tianYi.displayText.contains("丑（牛·"))
        assertTrue(profile.tianYi.displayText.contains("未（羊·"))
    }

    @Test
    fun `tianyi displays the complete year-stem and day-stem lookup with zodiac and locations`() {
        val cycles = cycles("辛未", "丁酉", "甲子", "己巳")
        val tianYi = BaziProfileAnalyzer.analyze(cycles, cycles[2].heavenStem).tianYi

        assertEquals(listOf("丑", "未", "午", "寅"), tianYi.targetBranches)
        assertTrue(tianYi.displayText.contains("日干甲"))
        assertTrue(tianYi.displayText.contains("年干辛"))
        assertTrue(tianYi.displayText.contains("丑（牛"))
        assertTrue(tianYi.displayText.contains("未（羊·年支"))
        assertTrue(tianYi.displayText.contains("午（马"))
        assertTrue(tianYi.displayText.contains("寅（虎"))
    }

    @Test
    fun `absent target is not falsely marked afflicted`() {
        val cycles = cycles("丙子", "辛卯", "甲辰", "己亥")
        val profile = BaziProfileAnalyzer.analyze(cycles, cycles[2].heavenStem)

        assertFalse(profile.luShen.isAfflicted)
        assertTrue(profile.luShen.displayText.contains("命局未见"))
    }

    @Test
    fun `strength distinguishes strongly supported and strongly drained charts`() {
        val strong = cycles("甲寅", "丁卯", "甲子", "乙亥")
        val weak = cycles("庚申", "乙酉", "甲午", "庚午")

        assertEquals(DayMasterStrength.STRONG, BaziProfileAnalyzer.analyze(strong, strong[2].heavenStem).strength.level)
        assertEquals(DayMasterStrength.WEAK, BaziProfileAnalyzer.analyze(weak, weak[2].heavenStem).strength.level)
        assertEquals("增加克泄耗", BaziProfileAnalyzer.analyze(strong, strong[2].heavenStem).strength.balanceDirection)
        assertEquals("补生扶力", BaziProfileAnalyzer.analyze(weak, weak[2].heavenStem).strength.balanceDirection)
    }

    @Test
    fun `pattern prioritizes exposed month-command stem`() {
        val chart = cycles("庚午", "甲申", "甲子", "丙寅")
        val pattern = BaziProfileAnalyzer.analyze(chart, chart[2].heavenStem).pattern

        assertEquals("七杀格", pattern.name)
        assertTrue(pattern.basis.contains("本气庚透于年干"))
    }

    @Test
    fun `peer month-command is skipped and the next exposed formal god establishes pattern`() {
        val chart = cycles("丙午", "丙寅", "甲子", "戊辰")
        val pattern = BaziProfileAnalyzer.analyze(chart, chart[2].heavenStem).pattern

        assertEquals("食神格", pattern.name)
        assertTrue(pattern.basis.contains("中气丙"))
        assertTrue(pattern.basis.contains("透于月干、年干"))
    }

    @Test
    fun `all peer visible stems do not enter the eight formal patterns`() {
        val chart = cycles("甲子", "乙丑", "甲辰", "乙亥")
        val pattern = BaziProfileAnalyzer.analyze(chart, chart[2].heavenStem).pattern

        assertEquals("无正八格", pattern.name)
        assertTrue(pattern.basis.contains("三干皆为比劫"))
    }

    private fun cycles(year: String, month: String, day: String, hour: String) =
        listOf(year, month, day, hour).map(SixtyCycle::fromName)

    private fun zodiac(branch: String) = "子丑寅卯辰巳午未申酉戌亥"
        .zip("鼠牛虎兔龙蛇马羊猴鸡狗猪")
        .toMap()
        .getValue(branch.single())
}
