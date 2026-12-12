package com.example.huangli.data.real.events

import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.EventDelta
import com.example.huangli.domain.model.EventLayer
import com.example.huangli.domain.model.EventReport
import com.example.huangli.domain.model.EventRuleHit
import com.example.huangli.domain.model.EventTopic
import com.example.huangli.domain.model.MarriageStatus
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectForecastEngineTest {
    private fun report(topic: EventTopic, ids: List<String>, layerEvidence: String): EventReport =
        TopicEventEngine.report(
            topic = topic,
            activation = 60.0,
            quality = 60.0,
            intensity = 50.0,
            stability = 60.0,
            hits = ids.map { id ->
                EventRuleHit(
                    ruleId = id,
                    title = id,
                    evidence = listOf(if (id == "layer-trigger") layerEvidence else "流年庚酉命中$id"),
                    delta = EventDelta(),
                )
            },
            godPowers = mapOf("正财" to 1.0, "偏财" to 0.5),
        )

    @Test fun careerSeparatesPositionOpportunityFromWorkPressure() {
        val opportunity = DirectForecastEngine.forecast(
            report(EventTopic.CAREER, listOf("layer-trigger", "official-supported", "official-resource-chain"), "流年甲寅天干甲为七杀"),
            EventLayer.YEAR,
        )
        val pressure = DirectForecastEngine.forecast(
            report(EventTopic.CAREER, listOf("layer-trigger", "official-pressure", "hurting-official"), "流年乙卯天干乙为正官"),
            EventLayer.YEAR,
        )
        assertEquals(DirectForecastTone.GOOD, opportunity.tone)
        assertTrue(opportunity.headline.contains("职位"))
        assertEquals(DirectForecastTone.WARNING, pressure.tone)
        assertTrue(pressure.detail.contains("上级") || pressure.detail.contains("考核"))
    }

    @Test fun sameScoresProduceDifferentGainAndLossConclusionsFromActualRules() {
        val gain = DirectForecastEngine.forecast(
            report(EventTopic.WEALTH, listOf("layer-trigger", "output-wealth", "carrying-supported"), "流年庚酉天干庚为食神"),
            EventLayer.YEAR,
        )
        val loss = DirectForecastEngine.forecast(
            report(EventTopic.WEALTH, listOf("layer-trigger", "peer-contend", "star-change"), "流年庚酉与原局财星相冲"),
            EventLayer.YEAR,
        )
        assertEquals("进财机会较强", gain.headline)
        assertEquals("破财风险高", loss.headline)
        assertNotEquals(gain.detail, loss.detail)
        assertTrue(gain.detail.contains("能力"))
        assertTrue(loss.detail.contains("竞争"))
    }

    @Test fun peachMustBeBroughtInByTheCurrentLayerAndNamesItsType() {
        val favorable = DirectForecastEngine.forecast(
            report(EventTopic.ROMANCE, listOf("layer-trigger", "peach-present", "peach-favorable"), "流年辛酉带入桃花"),
            EventLayer.YEAR,
        )
        assertEquals("正缘倾向桃花", favorable.peachType)
        assertTrue(favorable.headline.contains("酉金桃花"))

        val complicated = DirectForecastEngine.forecast(
            report(EventTopic.ROMANCE, listOf("layer-trigger", "peach-present", "peach-favorable", "complex-relationship"), "流月壬子带入桃花"),
            EventLayer.MONTH,
        )
        assertEquals("复杂桃花", complicated.peachType)
        assertTrue(complicated.detail.contains("暧昧"))

        val natalOnly = DirectForecastEngine.forecast(
            report(EventTopic.ROMANCE, listOf("layer-trigger", "peach-present"), "原局日支酉命中桃花"),
            EventLayer.YEAR,
        )
        assertEquals(null, natalOnly.peachType)
        assertEquals("没有新增桃花应期", natalOnly.headline)
    }

    @Test fun marriageNeedsMovementAndSupportAndRejectsDisruptedWindow() {
        val ready = DirectForecastEngine.forecast(
            report(EventTopic.MARRIAGE, listOf("layer-trigger", "palace-combine", "theme-favorable"), "流年乙亥与日支六合"),
            EventLayer.YEAR,
        )
        assertTrue(ready.isMarriageWindow)
        assertTrue(ready.headline.contains("结婚"))

        val onlyPeach = DirectForecastEngine.forecast(
            report(EventTopic.MARRIAGE, listOf("layer-trigger", "peach-present", "peach-favorable"), "流年辛酉带入桃花"),
            EventLayer.YEAR,
        )
        assertFalse(onlyPeach.isMarriageWindow)

        val disrupted = DirectForecastEngine.forecast(
            report(EventTopic.MARRIAGE, listOf("layer-trigger", "palace-combine", "theme-favorable", "palace-change", "complex-relationship"), "流年乙亥与日支有合有冲"),
            EventLayer.YEAR,
        )
        assertFalse(disrupted.isMarriageWindow)
        assertTrue(disrupted.headline.contains("不宜仓促结婚"))
    }

    @Test fun actualLifeHighlightsStayInsideTwentyToSixtyAndMonthsUseJieLabels() = runBlocking {
        val engine = LifeEventEngine()
        val life = engine.analyze(BaziRequest(LocalDate.of(1982, 9, 10), 6, 0, BaziGender.MALE))
        val annual = DirectForecastEngine.lifeHighlights(life)
        val allYears = annual.wealthGain + annual.wealthRisk + annual.marriage + annual.romance
        assertTrue(allYears.all { it.point.age in 20..60 })
        assertTrue(annual.romance.isNotEmpty())
        assertTrue(annual.wealthGain.isNotEmpty() || annual.wealthRisk.isNotEmpty())

        val targetYear = (annual.wealthGain + annual.wealthRisk + annual.marriage + annual.romance)
            .firstOrNull()?.point?.year ?: life.years.first().year
        val months = engine.months(life, targetYear)
        val monthly = DirectForecastEngine.monthHighlights(months)
        val selected = monthly.wealthGain + monthly.wealthRisk + monthly.marriage + monthly.romance
        assertTrue(selected.all { it.index in months.indices && it.period.label.contains("月") })
        assertTrue(months.all { it.label.contains(" · ") })
    }

    @Test fun actualUserHistoryFinds2021IncomeAnd2007MarriageWithoutCalling2038AFirstMarriage() = runBlocking {
        val life = LifeEventEngine().analyze(BaziRequest(LocalDate.of(1982, 8, 23), 6, 0, BaziGender.MALE))
        val context = MarriageContext(MarriageStatus.MARRIED, 2007)
        val year2007 = life.years.first { it.year == 2007 }
        val year2021 = life.years.first { it.year == 2021 }
        val year2038 = life.years.first { it.year == 2038 }

        val marriage2007 = DirectForecastEngine.forecast(year2007.analysis.report(EventTopic.MARRIAGE), EventLayer.YEAR, context, 2007)
        val wealth2021 = DirectForecastEngine.forecast(year2021.analysis.report(EventTopic.WEALTH), EventLayer.YEAR, context, 2021)
        val marriage2038 = DirectForecastEngine.forecast(year2038.analysis.report(EventTopic.MARRIAGE), EventLayer.YEAR, context, 2038)

        assertTrue(marriage2007.isMarriageTiming)
        assertTrue(marriage2007.headline.contains("已记录") && marriage2007.detail.contains("一致"))
        assertTrue(wealth2021.headline.contains("进财"))
        assertTrue(marriage2038.headline.contains("夫妻关系"))
        assertFalse(marriage2038.headline.contains("结婚") || marriage2038.headline.contains("订婚"))

        val highlights = DirectForecastEngine.lifeHighlights(life, limit = 50, marriageContext = context)
        assertTrue(highlights.wealthGain.any { it.point.year == 2021 })
        assertTrue(highlights.marriage.any { it.point.year == 2007 })
        val visibleHighlights = DirectForecastEngine.lifeHighlights(life, marriageContext = context)
        assertTrue(visibleHighlights.wealthGain.any { it.point.year == 2021 })
        assertTrue(visibleHighlights.marriage.any { it.point.year == 2007 })
    }
}
