package com.example.huangli.data.fake

import com.example.huangli.domain.model.HourLuck
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAlmanacRepositoryTest {
    @Test
    fun `day result is deterministic and marked as mock data`() = runBlocking {
        val date = LocalDate.of(2026, 9, 4)

        val first = FakeAlmanacRepository.getDay(date)
        val second = FakeAlmanacRepository.getDay(date)

        assertEquals(first, second)
        assertTrue(first.metadata.isMockData)
        assertEquals(12, first.hours.size)
        assertTrue(first.hours.any { it.luck == HourLuck.AUSPICIOUS })
    }

    @Test
    fun `month result contains every calendar day`() = runBlocking {
        val month = YearMonth.of(2028, 2)

        val days = FakeAlmanacRepository.getMonth(month)

        assertEquals(29, days.size)
        assertEquals(month.atDay(1), days.first().date)
        assertEquals(month.atEndOfMonth(), days.last().date)
    }
}
