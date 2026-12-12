package com.example.huangli.data.real

import java.time.LocalDate
import com.example.huangli.domain.model.YijiTermGlossary
import com.tyme.culture.Taboo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TymeYijiRuleEngineTest {
    private val calendar = TymeCalendarCalculator()
    private val engine = TymeYijiRuleEngine()

    @Test
    fun `official documentation sample has stable suitable and avoid lists`() {
        val result = engine.evaluate(calendar.calculate(LocalDate.of(2024, 6, 26)))

        assertEquals(
            listOf("嫁娶", "祭祀", "理发", "作灶", "修饰垣墙", "平治道涂", "整手足甲", "沐浴", "冠笄"),
            result.suitable,
        )
        assertEquals(listOf("破土", "出行", "栽种"), result.avoid)
        assertTrue(result.suitable.toSet().intersect(result.avoid.toSet()).isEmpty())
    }

    @Test
    fun `rule metadata discloses lookup key and conflict policy`() {
        val result = engine.evaluate(calendar.calculate(LocalDate.of(2024, 6, 26)))

        assertEquals("tyme-day-taboo-1.5.1", result.metadata.ruleSetId)
        assertTrue(result.metadata.lookupKey.contains("月支"))
        assertTrue(result.metadata.lookupKey.contains("日柱"))
        assertTrue(result.metadata.conflictPolicy.contains("忌优先"))
    }

    @Test
    fun `every Tyme yiji term has a dedicated plain-language explanation`() {
        Taboo.NAMES.forEach { name ->
            val meaning = YijiTermGlossary.meaningOf(name)
            assertTrue("missing explanation for $name", !meaning.contains("暂无更细"))
            assertTrue("explanation too short for $name", meaning.length > 3)
        }
    }
}
