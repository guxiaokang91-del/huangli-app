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

        assertEquals(profile.strength.toString(), DayMasterStrength.SLIGHTLY_WEAK, profile.strength.level)
        assertFalse(profile.strength.deLing)
        assertTrue(profile.strength.deDi)
        assertTrue(profile.strength.deZhu)
        assertTrue(profile.strength.hasRoot)
        assertEquals(1, profile.strength.strongRootCount)
        assertEquals(2, profile.strength.weakRootCount)
        assertTrue(profile.strength.monthCommandText.contains("食神"))
        assertTrue(profile.strength.rootText.contains("戌本气戊强根"))
        assertTrue(profile.strength.rootText.contains("申余气戊弱根"))
        assertTrue(profile.strength.rootText.contains("寅余气戊弱根"))
        assertTrue(profile.useGod.interactionEvidence.any { "寅" in it && "申" in it && "冲" in it })
        assertEquals("不从", profile.useGod.followPattern)
        assertEquals("火", profile.useGod.fuyiUseGod)
        assertEquals("土", profile.useGod.fuyiJoyGod)
        assertEquals("丙", profile.useGod.tiaohouPrimary)
        assertEquals("癸", profile.useGod.tiaohouSecondary)
        assertEquals("甲", profile.useGod.tiaohouThird)
        assertEquals(profile.useGod.ranking.toString(), "火", profile.useGod.comprehensiveUseGod)
        assertEquals(profile.useGod.ranking.toString(), "土", profile.useGod.comprehensiveJoyGod)
    }

    @Test
    fun `clash reduces roots without deleting them`() {
        val chart = cycles("壬戌", "戊申", "戊寅", "乙卯")
        val strength = BaziStrengthEngine.calculate(chart, "戊").result

        assertTrue(strength.hasRoot)
        assertEquals(3, strength.strongRootCount + strength.weakRootCount)
        assertTrue(strength.rootText.contains("申余气戊弱根（0.42）"))
        assertTrue(strength.rootText.contains("寅余气戊弱根（0.27）"))
    }

    private fun cycles(year: String, month: String, day: String, hour: String) =
        listOf(year, month, day, hour).map(SixtyCycle::fromName)
}
