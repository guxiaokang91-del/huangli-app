package com.example.huangli

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.huangli.data.real.events.EventNarrator
import com.example.huangli.domain.model.*
import com.example.huangli.ui.events.EventReportCard
import com.example.huangli.ui.events.LifeLineChart
import com.example.huangli.ui.theme.HuangliTheme
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** 仅使用内存示例渲染组件，不读取或改写出生资料、收藏及提醒。 */
class EventReadingInstrumentedTest {
    @get:Rule val compose = createComposeRule()
    private val report = EventReport(EventTopic.WEALTH, 75.0, 60.0, 50.0, 45.0, 58.5,
        emptyList(), emptyList(), listOf(
            EventRuleHit("output-wealth", "食伤生财", listOf("流年庚申天干庚为食神，力量0.7", "年壬戌天干壬为偏财，力量0.9"), EventDelta(5.0, 8.0, 5.0)),
            EventRuleHit("peer-contend", "比劫争财", listOf("月戊申天干戊为比肩，力量1.2"), EventDelta(6.0, -9.0, 8.0, -10.0)),
        ), listOf(EventMetric("综合财运", 58.5, "激活75.0×0.2 + 质量60.0×0.5 + 稳定45.0×0.3")), "旧版内部公式摘要")

    @Test fun detailsShowPlainAdviceAndExpandActualPillarsWithoutScores() {
        compose.setContent {
            HuangliTheme(largeText = true) {
                Column(Modifier.width(320.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(12.dp)) {
                    EventReportCard(report)
                }
            }
        }
        compose.onNodeWithText(EventNarrator.headline(report)).assertIsDisplayed()
        compose.onNodeWithText("可以留意").assertIsDisplayed()
        compose.onNodeWithText("要注意").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("为什么这样说").performScrollTo().performClick()
        compose.onNodeWithText("对应命盘：流年庚申天干庚为食神").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("对应命盘：月戊申天干戊为比肩").performScrollTo().assertIsDisplayed()
        listOf("+5.0", "-9.0", "58.5", "力量0.7", "细项公式", "综合指数", "旧版内部公式摘要").forEach {
            compose.onAllNodesWithText(it, substring = true).assertCountEquals(0)
        }
        compose.onNodeWithText("收起原因").performScrollTo().performClick()
        compose.onNodeWithText("对应命盘：月戊申天干戊为比肩").assertDoesNotExist()
    }

    @Test fun chartShowsTwentyToSixtyAndTapOpensTheCorrespondingYear() {
        var selected: Int? = null
        val years = (20..60).map { age ->
            val year = 1982 + age - 1
            LifeYearPoint(year, age, EventPeriodAnalysis("$year", LocalDateTime.of(year, 2, 4, 0, 0),
                LocalDateTime.of(year + 1, 2, 4, 0, 0), emptyList(), EventTopic.entries.map { report.copy(eventType = it) }))
        }
        compose.setContent { HuangliTheme { Column(Modifier.width(320.dp)) { LifeLineChart(years) { selected = it } } } }
        listOf("20岁", "30岁", "40岁", "50岁", "60岁").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        listOf("10岁", "70岁", "80岁", "100").forEach { compose.onNodeWithText(it).assertDoesNotExist() }
        compose.onNodeWithTag("life_curves").performTouchInput { click(center) }
        compose.runOnIdle { assertEquals(2021, selected) }
    }
}
