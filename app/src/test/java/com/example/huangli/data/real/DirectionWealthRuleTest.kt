package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.FiveElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectionWealthRuleTest {
    @Test
    fun `twelve configured days map to their pure elements`() {
        val expected = mapOf(
            "庚申" to FiveElement.METAL, "辛酉" to FiveElement.METAL,
            "甲寅" to FiveElement.WOOD, "乙卯" to FiveElement.WOOD,
            "壬子" to FiveElement.WATER, "癸亥" to FiveElement.WATER,
            "丙午" to FiveElement.FIRE, "丁巳" to FiveElement.FIRE,
            "戊辰" to FiveElement.EARTH, "己丑" to FiveElement.EARTH,
            "己未" to FiveElement.EARTH, "戊戌" to FiveElement.EARTH,
        )

        assertEquals(expected, expected.mapValues { DirectionWealthRule.elementOfSpecialDay(it.key) })
        assertEquals(null, DirectionWealthRule.elementOfSpecialDay("甲子"))
    }

    @Test
    fun `strong ding fire uses metal wealth days and west direction`() {
        val advice = DirectionWealthRule.evaluate("丁", DayMasterStrength.STRONG, "庚申")

        assertTrue(advice.isRecommendedDay)
        assertEquals(setOf(FiveElement.METAL), advice.targetElements)
        assertEquals("财星", advice.matchedRole)
        assertTrue(advice.title.contains("西方"))
    }

    @Test
    fun `balanced day master follows wealth direction`() {
        val advice = DirectionWealthRule.evaluate("壬", DayMasterStrength.BALANCED, "丙午")

        assertTrue(advice.isRecommendedDay)
        assertEquals("财星", advice.matchedRole)
        assertEquals(FiveElement.FIRE, advice.dayElement)
    }

    @Test
    fun `weak ding fire accepts resource and peer days`() {
        val resource = DirectionWealthRule.evaluate("丁", DayMasterStrength.WEAK, "甲寅")
        val peer = DirectionWealthRule.evaluate("丁", DayMasterStrength.WEAK, "丙午")
        val wealth = DirectionWealthRule.evaluate("丁", DayMasterStrength.WEAK, "庚申")

        assertTrue(resource.isRecommendedDay)
        assertEquals("印星", resource.matchedRole)
        assertTrue(peer.isRecommendedDay)
        assertEquals("比劫", peer.matchedRole)
        assertFalse(wealth.isRecommendedDay)
    }

    @Test
    fun `earth direction is city center`() {
        val advice = DirectionWealthRule.evaluate("甲", DayMasterStrength.STRONG, "戊辰")

        assertTrue(advice.isRecommendedDay)
        assertEquals("城市中心", advice.dayElement?.direction)
    }
}
