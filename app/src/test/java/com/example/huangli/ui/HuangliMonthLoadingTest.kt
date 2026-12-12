package com.example.huangli.ui

import com.example.huangli.domain.model.*
import com.example.huangli.domain.repository.AlmanacRepository
import com.example.huangli.ui.calendar.monthCells
import java.time.LocalDate
import java.time.YearMonth
import java.util.Collections
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HuangliMonthLoadingTest {
    @Test fun `empty or stale data still creates every date cell for the selected month`() {
        val month = YearMonth.of(2026, 2)
        val stale = summary(LocalDate.of(2026, 1, 1), "十三")
        val cells = monthCells(month, listOf(stale))
        assertEquals(28, cells.size)
        assertEquals(month.atDay(1), cells.first().date)
        assertEquals(month.atEndOfMonth(), cells.last().date)
        assertTrue(cells.all { YearMonth.from(it.date) == month })
        assertTrue(cells.all { it.lunarDayText == "\u00A0" })
    }

    @Test fun `loaded summaries replace only their matching placeholders`() {
        val month = YearMonth.of(2024, 2)
        val loaded = listOf(summary(month.atDay(1), "廿二"), summary(month.atDay(29), "二十"))
        val cells = monthCells(month, loaded)
        assertEquals(29, cells.size)
        assertEquals("廿二", cells.first().lunarDayText)
        assertEquals("二十", cells.last().lunarDayText)
        assertEquals("\u00A0", cells[1].lunarDayText)
    }

    @Test fun `prefetch requests only previous and next months`() = runBlocking {
        val repository = RecordingRepository()
        val center = YearMonth.of(2026, 9)
        val result = prefetchAdjacentMonths(repository, center)
        assertEquals(setOf(center.minusMonths(1), center.plusMonths(1)), result.keys)
        assertEquals(result.keys, repository.requested.toSet())
        assertFalse(center in repository.requested)
    }

    private fun summary(date: LocalDate, lunar: String) = AlmanacDaySummary(date, lunar, null, "甲", "子")

    private class RecordingRepository : AlmanacRepository {
        val requested = Collections.synchronizedList(mutableListOf<YearMonth>())
        override suspend fun getDay(date: LocalDate): AlmanacDay = error("not used")
        override suspend fun getMonth(month: YearMonth): List<AlmanacDaySummary> {
            requested += month
            return (1..month.lengthOfMonth()).map { AlmanacDaySummary(month.atDay(it), "初一", null, "甲", "子") }
        }
    }
}
