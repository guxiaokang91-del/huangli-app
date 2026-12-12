package com.example.huangli.data.real

import org.junit.Assert.*
import org.junit.Test

class TraditionalPersonalRuleEngineTest {
    @Test fun fourStrikeTableCoversAllTwelveNatalBranches() {
        mapOf(
            "亥子丑" to "未",
            "寅卯辰" to "戌",
            "巳午未" to "丑",
            "申酉戌" to "辰",
        ).forEach { (group, taboo) ->
            group.map(Char::toString).forEach { branch ->
                assertEquals(taboo, TraditionalPersonalRuleEngine.tabooBranch(branch))
            }
        }
    }

    @Test fun fourStrikeChecksAnnualAndDailyBranchesSeparately() {
        val annual = TraditionalPersonalRuleEngine.fourStrike("卯", "戌", "子")!!
        assertTrue(annual.yearMatched)
        assertFalse(annual.dayMatched)
        assertTrue(annual.message.contains("生肖兔"))

        val daily = TraditionalPersonalRuleEngine.fourStrike("卯", "申", "戌")!!
        assertFalse(daily.yearMatched)
        assertTrue(daily.dayMatched)

        val both = TraditionalPersonalRuleEngine.fourStrike("卯", "戌", "戌")!!
        assertTrue(both.yearMatched && both.dayMatched)
        assertNull(TraditionalPersonalRuleEngine.fourStrike("卯", "申", "子"))
    }

    @Test fun ziAndShenChenRulesRetainExactEvidence() {
        val direct = TraditionalPersonalRuleEngine.natalPsychology(listOf("戌", "子", "寅", "卯")).single()
        assertTrue(direct.evidence.contains("见子"))
        val arched = TraditionalPersonalRuleEngine.natalPsychology(listOf("戌", "申", "寅", "辰")).single()
        assertTrue(arched.evidence.contains("申辰拱子"))
        assertTrue(arched.message.contains("不是医学心理诊断"))

        val completed = TraditionalPersonalRuleEngine.annualPsychology(listOf("申", "辰", "寅", "卯"), "子").single()
        assertTrue(completed.evidence.contains("申子辰三合结构"))
        assertTrue(completed.evidence.contains("是否化水仍另查合化条件"))
        assertTrue(TraditionalPersonalRuleEngine.annualPsychology(listOf("戌", "辰", "寅", "卯"), "申").single().evidence.contains("申辰拱子"))
        assertTrue(TraditionalPersonalRuleEngine.annualPsychology(listOf("戌", "丑", "寅", "卯"), "午").isEmpty())
    }
}
