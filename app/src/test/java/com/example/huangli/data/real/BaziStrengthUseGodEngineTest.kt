package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrength
import com.tyme.sixtycycle.SixtyCycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BaziStrengthUseGodEngineTest {
    @Test
    fun `tiaohou table covers all 120 day-stem and month-branch combinations`() {
        assertEquals(10, TiaohouRules.table.size)
        TiaohouRules.table.forEach { (_, months) -> assertEquals(12, months.size) }

        val wuShen = TiaohouRules.get("戊", "申")
        assertEquals("丙", wuShen.primary)
        assertEquals("癸", wuShen.secondary)
        assertEquals("甲", wuShen.third)
    }

    @Test
    fun `sample chart is traced as slightly weak rooted and prioritizes fire then earth`() {
        val chart = cycles("壬戌", "戊申", "戊寅", "乙卯")
        val profile = BaziProfileAnalyzer.analyze(chart, chart[2].heavenStem)

        assertTrue(profile.strength.toString(), profile.strength.level.isWeakSide)
        assertFalse(profile.strength.deLing)
        assertTrue(profile.strength.deDi)
        assertTrue(profile.strength.deZhu)
        assertTrue(profile.strength.hasRoot)
        assertTrue(profile.strength.strongRootCount + profile.strength.weakRootCount >= 2)
        assertTrue(profile.strength.monthCommandText.contains("申"))
        assertTrue(profile.useGod.interactionEvidence.any { "寅" in it && "申" in it && "冲" in it })
        assertTrue(profile.useGod.followPattern.startsWith("否"))
        assertEquals("火", profile.useGod.fuyiUseGod)
        assertEquals("土", profile.useGod.fuyiJoyGod)
        assertTrue(profile.useGod.comprehensiveUseGod in setOf("火", "土", "水", "木", "金"))
        assertEquals(5, profile.useGod.ranking.size)
    }

    @Test
    fun `clash reduces roots without deleting them`() {
        val chart = cycles("壬戌", "戊申", "戊寅", "乙卯")
        val strength = BaziStrengthEngine.calculate(chart, "戊").result

        assertTrue(strength.hasRoot)
        assertTrue(strength.strongRootCount + strength.weakRootCount >= 2)
        assertTrue(strength.rootText.contains("保留"))
    }

    private fun cycles(year: String, month: String, day: String, hour: String) =
        listOf(year, month, day, hour).map(SixtyCycle::fromName)
}
