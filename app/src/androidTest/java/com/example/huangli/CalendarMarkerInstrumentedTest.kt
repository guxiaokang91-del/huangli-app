package com.example.huangli

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.ui.calendar.CalendarDayCell
import com.example.huangli.ui.theme.HuangliTheme
import java.time.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CalendarMarkerInstrumentedTest {
    @get:Rule val compose = createComposeRule()
    @Test fun markerHasItsOwnSpaceAbovePillarsWithLargeText() {
        val date = LocalDate.of(2026, 10, 1)
        compose.setContent {
            HuangliTheme(largeText = true) {
                Row {
                    CalendarDayCell(AlmanacDaySummary(date, "廿一", "节", "戊", "申"), true, false, {}, Modifier.width(44.dp))
                    CalendarDayCell(AlmanacDaySummary(date.plusDays(1), "廿二", "气", "己", "酉"), false, false, {}, Modifier.width(44.dp))
                }
            }
        }
        listOf(date, date.plusDays(1)).forEach {
            val badge = compose.onNodeWithTag("calendar_marker_$it", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val pillar = compose.onNodeWithTag("calendar_pillar_$it", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue("badge must not overlap pillar", badge.bottom <= pillar.top)
        }
    }
}
