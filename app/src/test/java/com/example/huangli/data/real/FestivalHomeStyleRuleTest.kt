package com.example.huangli.data.real

import org.junit.Assert.assertEquals
import org.junit.Test

class FestivalHomeStyleRuleTest {
    @Test
    fun `major Chinese festivals use celebration style`() {
        listOf("春节", "清明节", "五一劳动节", "中秋节", "国庆节").forEach { festival ->
            assertEquals(HomeFestivalMood.CELEBRATION, FestivalHomeStyleRule.resolve(listOf(festival), null).mood)
        }
        assertEquals(HomeFestivalMood.CELEBRATION, FestivalHomeStyleRule.resolve(emptyList(), "清明").mood)
    }

    @Test
    fun `great person death anniversary uses memorial style`() {
        val style = FestivalHomeStyleRule.resolve(listOf("毛泽东逝世纪念日"), null)
        assertEquals(HomeFestivalMood.MEMORIAL, style.mood)
    }

    @Test
    fun `ordinary memorial day does not trigger great person style`() {
        assertEquals(HomeFestivalMood.NORMAL, FestivalHomeStyleRule.resolve(listOf("世界扫盲日"), null).mood)
    }
}
