package com.example.huangli.data.real.events

import com.example.huangli.domain.model.*
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class EventNarratorTest {
    private fun report(ids: List<String>, topic: EventTopic = EventTopic.WEALTH, activation: Double = 60.0,
        quality: Double = 50.0, stability: Double = 65.0) = TopicEventEngine.report(
        topic, activation, quality, 40.0, stability,
        ids.map { EventRuleHit(it, "内部标题", listOf("流年壬子天干壬为偏财，力量0.7"), EventRuleConfig.deltas[it] ?: EventDelta()) },
        mapOf("偏财" to 0.7),
    )

    @Test fun everyConfiguredEventRuleHasAPlainExplanation() {
        val reading = EventNarrator.read(report(EventRuleConfig.deltas.keys.toList()))
        assertEquals(EventRuleConfig.deltas.keys, reading.reasons.flatMap { it.ruleIds }.toSet())
        assertTrue(reading.reasons.all { it.text.isNotBlank() && it.sources.isNotEmpty() })
        assertTrue(reading.reasons.all { reason -> reason.sources.all { it == "流年壬子天干壬为偏财" } })
    }

    @Test fun formulaAndBaselineRowsAreNeverRenderedAsLifeAdvice() {
        val reading = EventNarrator.read(report(listOf("base", "duration-weight", "composite-and-text", "unknown-rule")))
        assertTrue(reading.reasons.isEmpty())
        assertTrue(reading.opportunities.isEmpty())
        assertTrue(reading.cautions.isEmpty())
    }

    @Test fun sameScoresButDifferentRuleHitsProduceDifferentSpecificAdvice() {
        val capability = EventNarrator.read(report(listOf("output-wealth")))
        val help = EventNarrator.read(report(listOf("resource-peer-help")))
        assertEquals(capability.headline, help.headline)
        assertNotEquals(capability.opportunities.first().text, help.opportunities.first().text)
        assertTrue(capability.opportunities.first().text.contains("能力和产出"))
        assertTrue(help.opportunities.first().text.contains("补充支持"))
        assertTrue(capability.cautions.isEmpty())
    }

    @Test fun highActivationIsNotPresentedAsGoodQuality() {
        EventTopic.entries.forEach { topic ->
            val pressured = EventNarrator.read(report(listOf("theme-present", "theme-adverse"), topic, activation = 100.0, quality = 20.0))
            val favorable = EventNarrator.read(report(listOf("theme-present", "theme-favorable"), topic, activation = 100.0, quality = 80.0))
            assertNotEquals(pressured.headline, favorable.headline)
            assertTrue(pressured.cautions.isNotEmpty())
            assertFalse(pressured.headline.contains("条件较好"))
        }
    }

    @Test fun topicsAreExplainedSeparatelyWithoutInventingMaritalStatus() {
        val romance = EventNarrator.read(report(listOf("peach-present"), EventTopic.ROMANCE))
        val marriage = EventNarrator.read(report(listOf("peach-present"), EventTopic.MARRIAGE))
        assertNotEquals(romance.reasons.single().text, marriage.reasons.single().text)
        val palace = EventNarrator.read(report(listOf("palace-change"), EventTopic.MARRIAGE)).cautions.single().text
        assertTrue(palace.contains("不等于会分手或离婚"))
        assertFalse(palace.contains("你的丈夫"))
        assertFalse(palace.contains("你的妻子"))
    }

    @Test fun knownPowerFormatsAreCleanedAndUnrecognizedMathIsNotShown() {
        assertEquals("年戌本气戊强根；月申余气戊弱根", EventNarrator.plainEvidence("年戌本气戊强根（0.90）；月申余气戊弱根（0.36）"))
        assertEquals("申 月令以庚食神司令，泄身", EventNarrator.plainEvidence("申 月令以庚食神司令，泄身，月令修正-1.50"))
        listOf("激活+15.0", "质量-12.0", "普通力量净值：-0.05", "上层财运质量75.0", "激活×0.2 + 质量×0.5 = 50", "来源规则：theme-present").forEach {
            assertNull(it, EventNarrator.plainEvidence(it))
        }
    }

    @Test fun transitionRulesAreDeduplicatedButKeepTheirSeparateTimeScopes() {
        val r = report(emptyList()).copy(triggeredRules = listOf(
            EventRuleHit("segment-0:theme-present", "主题", listOf("2026-02-04T04:00 至 2026-07-01T12:30，大运丙午，时间权重0.40", "流年壬子天干壬为偏财，力量0.7"), EventDelta()),
            EventRuleHit("segment-1:theme-present", "主题", listOf("2026-07-01T12:30 至 2027-02-04T04:00，大运丁未，时间权重0.60", "流年壬子天干壬为偏财，力量0.7"), EventDelta()),
        ))
        val reason = EventNarrator.read(r).reasons.single()
        assertEquals(2, reason.ruleIds.size)
        assertEquals(2, reason.sources.size)
        assertTrue(reason.sources[0].contains("大运丙午"))
        assertTrue(reason.sources[1].contains("大运丁未"))
        assertTrue(reason.sources.none { it.contains("时间权重") || it.contains("力量0.7") })
    }

    @Test fun actualAnnualAndMonthlyReadingsKeepEvidenceWithoutDebugNumbers() = runBlocking {
        val engine = LifeEventEngine()
        val life = engine.analyze(BaziRequest(LocalDate.of(1982, 9, 10), 6, 0, BaziGender.MALE), 45, 45)
        val reports = life.natal.reports + life.years.flatMap { it.analysis.reports } + engine.months(life, 2026).flatMap { it.reports }
        reports.forEach { report ->
            val reading = EventNarrator.read(report)
            assertTrue(reading.reasons.isNotEmpty())
            assertTrue(reading.reasons.all { reason -> reason.ruleIds.all { id -> report.triggeredRules.any { it.ruleId == id } } })
            reading.reasons.forEach { reason ->
                assertTrue("Missing readable source: ${reason.ruleIds}", reason.sources.isNotEmpty())
                (listOf(reason.text) + reason.sources).forEach { text ->
                    assertFalse(text, Regex("[+×=]|(?<!\\d)-\\d+\\.\\d+|时间权重|模板阈值|指数").containsMatchIn(text))
                }
            }
        }
    }
}
