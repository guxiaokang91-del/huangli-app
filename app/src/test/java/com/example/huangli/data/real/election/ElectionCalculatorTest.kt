package com.example.huangli.data.real.election

import com.example.huangli.domain.model.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Duration
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ElectionCalculatorTest {
    @Test fun `explicit avoid wins over suitable and yellow hour`() {
        val verdict = ActivitySuitabilityRules.verdict("入宅", listOf("入宅"), listOf("入宅"))
        assertEquals(ElectionVerdict.AVOID, verdict)
        assertEquals(ElectionGrade.REJECTED, ActivitySuitabilityRules.grade(verdict, ElectionVerdict.SUITABLE, true, false, false))
        assertEquals(ElectionGrade.REJECTED, ActivitySuitabilityRules.grade(ElectionVerdict.SUITABLE, verdict, true, false, false))
    }

    @Test fun `unlisted activity stays unknown and moving is not entering a home`() {
        assertEquals(ElectionVerdict.UNKNOWN, ActivitySuitabilityRules.verdict("入宅", listOf("移徙"), listOf("安床")))
        assertEquals(ElectionGrade.INSUFFICIENT, ActivitySuitabilityRules.grade(ElectionVerdict.UNKNOWN, ElectionVerdict.UNKNOWN, true, false, false))
    }

    @Test fun `blanket taboos retain explicit exceptions only for remaining activities`() {
        assertEquals(ElectionVerdict.AVOID, ActivitySuitabilityRules.verdict("入宅", listOf("诸事不宜"), emptyList()))
        assertEquals(ElectionVerdict.SUITABLE, ActivitySuitabilityRules.verdict("祭祀", listOf("祭祀", "馀事勿取"), emptyList()))
        assertEquals(ElectionVerdict.AVOID, ActivitySuitabilityRules.verdict("入宅", listOf("祭祀", "馀事勿取"), emptyList()))
        assertEquals(ElectionVerdict.AVOID, ActivitySuitabilityRules.verdict("入宅", listOf("入宅"), listOf("诸事不宜")))
    }

    @Test fun `personal conflict can downgrade or exclude but never override an activity taboo`() {
        assertEquals(ElectionGrade.ALTERNATIVE, ActivitySuitabilityRules.grade(ElectionVerdict.SUITABLE, ElectionVerdict.SUITABLE, true, true, false))
        assertEquals(ElectionGrade.REJECTED, ActivitySuitabilityRules.grade(ElectionVerdict.SUITABLE, ElectionVerdict.SUITABLE, true, true, true))
    }

    @Test fun `civil day retains distinct early and late zi intervals covering 24 hours`() {
        val date = LocalDate.of(2026, 9, 6)
        val spans = ElectionCalendarAdapter.intervals(date, 0, 24)
        assertEquals(13, spans.size)
        assertEquals(date.atStartOfDay(), spans.first().first)
        assertEquals(date.plusDays(1).atStartOfDay(), spans.last().second)
        assertEquals(86400L, spans.sumOf { Duration.between(it.first, it.second).seconds })
        spans.zipWithNext().forEach { (a, b) -> assertEquals(a.second, b.first) }
        val early = ElectionCalendarAdapter.snapshot(spans.first().first)
        val late = ElectionCalendarAdapter.snapshot(spans.last().first)
        assertTrue(early.pillars[3].endsWith("子"))
        assertTrue(late.pillars[3].endsWith("子"))
        assertNotEquals(early.pillars[2], late.pillars[2])
    }

    @Test fun `a lichun interval never spans a change of year or month pillars`() {
        val spans = ElectionCalendarAdapter.intervals(LocalDate.of(2024, 2, 4), 0, 24)
        assertTrue(spans.size > 13)
        spans.forEach { (start, end) ->
            assertEquals("$start—$end", ElectionCalendarAdapter.snapshot(start).pillars, ElectionCalendarAdapter.snapshot(end.minusSeconds(1)).pillars)
        }
        assertNotEquals(ElectionCalendarAdapter.snapshot(spans.first().first).pillars[0], ElectionCalendarAdapter.snapshot(spans.last().first).pillars[0])
    }

    @Test fun `requested office hours are clipped exactly`() {
        val date = LocalDate.of(2026, 9, 6)
        val spans = ElectionCalendarAdapter.intervals(date, 9, 18)
        assertEquals(date.atTime(9, 0), spans.first().first)
        assertEquals(date.atTime(18, 0), spans.last().second)
        assertEquals(9 * 3600L, spans.sumOf { Duration.between(it.first, it.second).seconds })
    }

    @Test fun `full scan retains exclusion evidence and recommendations satisfy both day and hour rules`() = runBlocking {
        val request = ElectionRequest(ElectionActivity.MARRY, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30))
        val progress = mutableListOf<Int>()
        val result = TraditionalElectionCalculator().calculate(request) { done, _ -> progress += done }
        assertEquals(30, result.days.size)
        assertEquals((1..30).toList(), progress)
        val slots = result.days.flatMap { it.slots }
        assertTrue(slots.any { it.grade == ElectionGrade.PREFERRED })
        assertTrue(slots.any { it.grade == ElectionGrade.REJECTED })
        slots.forEach { slot ->
            assertTrue(slot.evidence.all { it.ruleId.isNotBlank() && it.source.isNotBlank() && it.detail.isNotBlank() })
            if (slot.grade == ElectionGrade.PREFERRED) {
                assertEquals(ElectionVerdict.SUITABLE, slot.dayVerdict)
                assertEquals(ElectionVerdict.SUITABLE, slot.hourVerdict)
                assertTrue(slot.yellowPath)
            }
            if (slot.dayVerdict == ElectionVerdict.AVOID || slot.hourVerdict == ElectionVerdict.AVOID) assertEquals(ElectionGrade.REJECTED, slot.grade)
        }
    }

    @Test fun `weekend filter and an empty date range of available weekdays do not invent candidates`() = runBlocking {
        val request = ElectionRequest(ElectionActivity.ENTER_HOME, LocalDate.of(2026, 9, 7), LocalDate.of(2026, 9, 11), weekendsOnly = true)
        assertTrue(TraditionalElectionCalculator().calculate(request).days.isEmpty())
        val weekend = TraditionalElectionCalculator().calculate(request.copy(endDate = LocalDate.of(2026, 9, 13)))
        assertEquals(2, weekend.days.size)
        assertTrue(weekend.days.all { it.date.dayOfWeek in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) })
    }

    @Test fun `two people retain their own conflicting evidence and natal charts are not replaced`() {
        val first = ElectionNatal("甲", listOf("甲子", "乙丑", "甲寅", "丙寅"), "日主甲")
        val second = ElectionNatal("乙", listOf("丙午", "乙丑", "戊辰", "丁卯"), "日主戊")
        val candidate = listOf("丙午", "丁酉", "庚午", "甲申")
        val original = first.pillars.toList()
        val match = NatalCompatibilityRules.compare(listOf(first, second), candidate)
        assertTrue(match.hasClash)
        assertTrue(match.notes.any { it.startsWith("甲：") && "年支子 相冲" in it })
        assertTrue(match.notes.any { it.startsWith("乙：") })
        assertEquals(original, first.pillars)
    }

    @Test fun `personal four strike day is rejected with explicit evidence`() = runBlocking {
        val start = LocalDate.of(2026, 9, 1)
        val date = (0L..59L).map(start::plusDays).first {
            ElectionCalendarAdapter.snapshot(it.atTime(12, 0)).pillars[2].endsWith("未")
        }
        // 2020-01-01 的干支年支为亥；亥子丑组按表忌未。
        val person = SavedBazi("four-strike", "测试命盘", "2020-01-01", 12, 0, BaziGender.MALE)
        val result = TraditionalElectionCalculator().calculate(
            ElectionRequest(ElectionActivity.TRAVEL, date, date, participants = listOf(person)),
        )
        assertTrue(result.days.single().slots.all { it.grade == ElectionGrade.REJECTED })
        assertTrue(result.days.single().slots.all { slot -> slot.evidence.any { it.ruleId == "personal-four-strike" } })
        assertTrue(result.days.single().slots.all { slot -> slot.personalNotes.any { "四击日" in it } })
    }

    @Test fun `invalid ranges duplicated participants and unsupported zones fail clearly`() {
        val day = LocalDate.of(2026, 9, 6)
        assertThrows(IllegalArgumentException::class.java) { ElectionRequest(ElectionActivity.OPEN, day, day.minusDays(1)) }
        assertThrows(IllegalArgumentException::class.java) { ElectionRequest(ElectionActivity.OPEN, day, day.plusDays(366)) }
        assertThrows(IllegalArgumentException::class.java) { ElectionRequest(ElectionActivity.OPEN, day, day, startHour = 18, endHour = 9) }
        assertThrows(IllegalArgumentException::class.java) { ElectionRequest(ElectionActivity.OPEN, day, day, zoneId = ZoneId.of("UTC")) }
        val person = SavedBazi("id", "测试", "1990-06-15", 14, 0, BaziGender.MALE)
        assertThrows(IllegalArgumentException::class.java) { ElectionRequest(ElectionActivity.MARRY, day, day, participants = listOf(person, person)) }
    }

    @Test fun `cancellation does not produce a partial successful result`() {
        assertThrows(CancellationException::class.java) {
            runBlocking {
                TraditionalElectionCalculator().calculate(ElectionRequest(ElectionActivity.OPEN, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30))) { done, _ ->
                    if (done == 1) throw CancellationException("cancel search")
                }
            }
        }
    }

    @Test fun `expanded important presets and custom activity preserve exact classical calculation logic`() = runBlocking {
        // Every non-custom preset must carry a non-blank classical Tyme term
        ElectionActivity.entries.filter { it != ElectionActivity.CUSTOM }.forEach { preset ->
            assertTrue("Preset ${preset.name} must have non-blank term", preset.term.isNotBlank())
        }

        // Custom resolver maps colloquial & exact classical terms accurately
        assertEquals("交易", ElectionCustomTermResolver.resolve("买新车提车"))
        assertEquals("嫁娶", ElectionCustomTermResolver.resolve("民政局领证"))
        assertEquals("上梁", ElectionCustomTermResolver.resolve("自建房上梁"))
        assertEquals("理发", ElectionCustomTermResolver.resolve("满月剃胎毛"))
        assertEquals("修造", ElectionCustomTermResolver.resolve("新店装修开工"))
        assertNull(ElectionCustomTermResolver.resolve("某未知自定义庆典"))

        // Custom ElectionRequest with resolved term ("交易") must produce identical slots & verdicts as preset TRADE ("交易")
        val start = LocalDate.of(2026, 9, 1)
        val end = LocalDate.of(2026, 9, 10)
        val calc = TraditionalElectionCalculator()
        val presetRes = calc.calculate(ElectionRequest(ElectionActivity.TRADE, start, end))
        val customRes = calc.calculate(
            ElectionRequest(
                activity = ElectionActivity.CUSTOM,
                startDate = start,
                endDate = end,
                customTitle = "新车提车",
                customTerm = "交易",
            ),
        )
        assertEquals("新车提车", customRes.request.effectiveTitle)
        assertEquals("交易", customRes.request.effectiveTerm)
        assertEquals(presetRes.days.map { it.date to it.grade }, customRes.days.map { it.date to it.grade })
    }
}
