package com.example.huangli.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GanzhiTextTest {
    @Test
    fun `all heavenly stems and earthly branches map to their five elements`() {
        "甲乙寅卯".forEach { assertEquals(GanzhiElement.WOOD, ganzhiElementOf(it)) }
        "丙丁巳午".forEach { assertEquals(GanzhiElement.FIRE, ganzhiElementOf(it)) }
        "戊己辰戌丑未".forEach { assertEquals(GanzhiElement.EARTH, ganzhiElementOf(it)) }
        "庚辛申酉".forEach { assertEquals(GanzhiElement.METAL, ganzhiElementOf(it)) }
        "壬癸子亥".forEach { assertEquals(GanzhiElement.WATER, ganzhiElementOf(it)) }
        assertNull(ganzhiElementOf('年'))
    }
}
