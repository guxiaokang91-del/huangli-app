package com.example.huangli.data.real.events

import com.example.huangli.data.real.*
import com.example.huangli.domain.model.*
import com.tyme.sixtycycle.SixtyCycle
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class LifeEventEngineTest {
    private fun facts(names: List<String> = listOf("壬戌", "戊申", "戊寅", "乙卯"), extras: List<EventPillar> = emptyList(), gender: BaziGender = BaziGender.MALE): EventFacts {
        val cycles = names.map(SixtyCycle::fromName)
        val natal = names.mapIndexed { i, p -> EventPillar(listOf("年", "月", "日", "时")[i], p, EventLayer.NATAL) }
        return DynamicEventEngine.analyze(natal, gender, BaziProfileAnalyzer.analyze(cycles, cycles[2].heavenStem).pattern, extras)
    }

    @Test fun natalUsesTheExistingStrengthAndUseGodRulesUnchanged() {
        val names = listOf("壬戌", "戊申", "戊寅", "乙卯")
        val cycles = names.map(SixtyCycle::fromName)
        val reference = BaziProfileAnalyzer.analyze(cycles, cycles[2].heavenStem)
        val snapshot = facts(names).snapshot
        assertEquals(reference.strength, snapshot.strength)
        assertEquals(reference.useGod, snapshot.useGod)
    }

    @Test fun extraLayersRecomputeWeightedPowerWithoutReplacingNatal() {
        val original = facts()
        val extras = listOf(EventPillar("大运", "丙午", EventLayer.DECADE), EventPillar("流年", "丁未", EventLayer.YEAR), EventPillar("流月", "庚寅", EventLayer.MONTH))
        val dynamic = facts(extras = extras)
        assertEquals(original.snapshot.pillars, dynamic.snapshot.pillars.take(4))
        assertNotEquals(original.snapshot.elementPowers, dynamic.snapshot.elementPowers)
        assertNotEquals(original.snapshot.strength.weightedIndex, dynamic.snapshot.strength.weightedIndex)
        assertTrue(dynamic.snapshot.strength.monthCommandText.startsWith("申 月令"))
        assertTrue(dynamic.snapshot.useGod.tiaohouReason.contains("当期寅"))
        assertEquals(dynamic.contributions.sumOf { it.power }, dynamic.snapshot.elementPowers.values.sum(), 0.00001)
        assertFalse(dynamic.contributions.any { it.index == 2 && it.visible })
        assertTrue(dynamic.contributions.all { it.power > 0 })
    }

    @Test fun strongRootsPreventForcedFollowPattern() {
        val snapshot = facts(listOf("甲寅", "丙寅", "甲寅", "甲子"), listOf(EventPillar("流年", "庚申", EventLayer.YEAR))).snapshot
        assertTrue(snapshot.strength.strongRootCount > 0)
        assertEquals("不从", snapshot.useGod.followPattern)
        assertTrue(snapshot.strength.evidence.any { it.contains("寅") })
    }

    @Test fun relationshipsCarryExactPillarIndicesAndThreeGroupTriggers() {
        val p = listOf("甲申", "丙子", "戊辰", "庚午", "甲申", "庚寅").mapIndexed { i, pillar -> EventPillar("位置$i", pillar, if (i < 4) EventLayer.NATAL else EventLayer.YEAR) }
        val relations = EventRelationEngine.analyze(p)
        assertTrue(relations.any { it.kind == "三合" && it.indices.containsAll(listOf(0, 1, 2)) })
        assertTrue(relations.any { it.kind == "伏吟" && it.indices == listOf(0, 4) })
        assertTrue(relations.any { it.kind == "反吟" && it.indices == listOf(0, 5) })
        assertTrue(relations.all { it.evidence.isNotBlank() && it.indices.all(p.indices::contains) })
        val meeting = EventRelationEngine.analyze(listOf("甲寅", "乙卯", "戊辰").map { EventPillar("柱", it, EventLayer.NATAL) })
        assertTrue(meeting.any { it.kind == "三会" })
    }

    @Test fun appearancesAndPalaceChangesHaveNoAutomaticQualityBonusOrMarriagePrediction() {
        listOf("theme-present", "theme-exposed", "theme-rooted", "peach-present", "palace-combine", "palace-change", "vault-trigger", "timing-overlap").forEach { id ->
            assertEquals(id, 0.0, EventRuleConfig.deltas.getValue(id).quality, 0.0)
        }
        val result = TopicEventEngine.analyze(facts(extras = listOf(EventPillar("流年", "癸亥", EventLayer.YEAR))))
        assertTrue(result.report(EventTopic.MARRIAGE).triggeredRules.any { it.ruleId == "palace-combine" })
        result.reports.forEach { assertFalse(it.summary.contains("一定")) }
    }

    @Test fun allRulesHaveEvidenceAndCanReconstructTheFourScores() {
        life.years.flatMap { it.analysis.segments }.forEach { segment ->
            segment.stage.reports.forEach { r ->
                assertTrue(r.triggeredRules.all { it.ruleId.isNotBlank() && it.evidence.isNotEmpty() })
                val b = EventRuleConfig.baseline
                assertEquals((b.activation + r.triggeredRules.sumOf { it.delta.activation }).coerceIn(0.0, 100.0), r.activationScore, 0.00001)
                assertEquals((b.quality + r.triggeredRules.sumOf { it.delta.quality }).coerceIn(0.0, 100.0), r.qualityScore, 0.00001)
                assertEquals((b.intensity + r.triggeredRules.sumOf { it.delta.intensity }).coerceIn(0.0, 100.0), r.intensityScore, 0.00001)
                assertEquals((b.stability + r.triggeredRules.sumOf { it.delta.stability }).coerceIn(0.0, 100.0), r.stabilityScore, 0.00001)
                assertTrue(r.metrics.all { it.score.isFinite() && it.score in 0.0..100.0 && it.basis.isNotBlank() })
            }
        }
    }

    @Test fun lifetimeHas41YearsAndUsesTheSameReportsForCurveAndDetails() {
        assertEquals((20..60).toList(), life.years.map { it.age })
        assertEquals(10, life.decades.size)
        assertEquals(life.years, life.allYears)
        assertEquals(41, life.allYears.size)
        assertEquals(2001, life.years.first().year)
        assertEquals(2041, life.years.last().year)
        life.years.forEach { point ->
            EventTopic.entries.forEach { topic ->
                val r = point.analysis.report(topic)
                val w = EventRuleConfig.compositeWeights
                assertEquals(r.activationScore * w[0] + r.qualityScore * w[1] + r.stabilityScore * w[2], r.compositeScore, 0.00001)
            }
        }
        life.windows.forEach {
            assertTrue(it.endYear >= it.startYear + EventRuleConfig.minimumWindowYears - 1)
            assertTrue(it.startYear >= life.years.first().year && it.endYear <= life.years.last().year)
        }
    }

    @Test fun decadeDrilldownCannotLeakYearsOutsideTheCurve() {
        val visible = life.visibleDecadeIndices()
        assertTrue(visible.isNotEmpty())
        assertTrue(visible.size < life.decades.size)
        val shown = visible.flatMap { index -> life.yearsInDecade(index) }
        assertEquals((20..60).toList(), shown.map { it.age }.distinct().sorted())
        assertTrue(life.decades.indices.filter { it !in visible }.all { life.yearsInDecade(it).isEmpty() })
        assertTrue(life.yearsInDecade(-1).isEmpty())
    }

    @Test fun monthlyDetailsRejectYearsOutsideRequestedAgeRange() {
        listOf(life.years.first().year - 1, life.years.last().year + 1).forEach { year ->
            assertThrows(IllegalArgumentException::class.java) { runBlocking { engine.months(life, year) } }
        }
    }

    @Test fun requestedRangeIsTheActualCalculationRange() = runBlocking {
        val progress = mutableListOf<Pair<Int, Int>>()
        val result = engine.analyze(request, 20, 20) { done, total -> progress += done to total }
        assertEquals(listOf(1 to 1), progress)
        assertEquals(listOf(20), result.allYears.map { it.age })
        assertEquals(result.years, result.allYears)
    }

    @Test fun selectedTopicOnlyCalculatesThatLifeAndMonthAnalysis() = runBlocking {
        val result = engine.analyze(request, 20, 21, topics = setOf(EventTopic.CAREER))
        assertEquals(listOf(EventTopic.CAREER), result.natal.reports.map { it.eventType })
        assertTrue(result.decades.all { it.stage.reports.map(EventReport::eventType) == listOf(EventTopic.CAREER) })
        assertTrue(result.years.all { it.analysis.reports.map(EventReport::eventType) == listOf(EventTopic.CAREER) })
        assertTrue(result.windows.all { it.topic == EventTopic.CAREER })
        val months = engine.months(result, result.years.first().year)
        assertTrue(months.all { it.reports.map(EventReport::eventType) == listOf(EventTopic.CAREER) })
    }

    @Test fun twelveMonthsUseExactJieBoundariesAndFiveTigerMonthStems() = runBlocking {
        val months = engine.months(life, 2026)
        assertEquals(12, months.size)
        assertEquals(LifeEventEngine.yearStart(2026), months.first().start)
        assertEquals(LifeEventEngine.yearStart(2027), months.last().endExclusive)
        assertTrue(months.zipWithNext().all { (a, b) -> a.endExclusive == b.start })
        val expectedBranches = "寅卯辰巳午未申酉戌亥子丑".map(Char::toString)
        months.forEachIndexed { index, month ->
            val pillar = month.segments.first().stage.snapshot.pillars.last()
            assertEquals(EventLayer.MONTH, pillar.layer)
            assertEquals(expectedBranches[index], pillar.pillar.takeLast(1))
            val expected = SixtyCycle.fromName("庚寅").next(index).name // 丙辛年庚寅起
            assertEquals(expected, pillar.pillar)
            assertEquals(pillar.pillar, month.start.toSolar().sixtyCycleHour.eightChar.month.name)
            assertEquals(pillar.pillar, month.endExclusive.minusSeconds(1).toSolar().sixtyCycleHour.eightChar.month.name)
        }
    }

    @Test fun beforeLiChunBirthUsesPreviousGanzhiYearForAge() = runBlocking {
        val result = engine.analyze(BaziRequest(LocalDate.of(1990, 1, 1), 0, 0, BaziGender.FEMALE), 10, 10)
        assertEquals(1998, result.years.single().year)
        val boundary = LifeEventEngine.yearStart(2026)
        assertNotEquals(boundary.minusSeconds(1).toSolar().sixtyCycleHour.eightChar.year.name, boundary.toSolar().sixtyCycleHour.eightChar.year.name)
    }

    @Test fun allFiveTigerYearStemGroupsAreCovered() = runBlocking {
        mapOf(2024 to "丙寅", 2025 to "戊寅", 2026 to "庚寅", 2027 to "壬寅", 2028 to "甲寅").forEach { (year, first) ->
            val months = engine.months(life, year)
            months.forEachIndexed { index, month -> assertEquals(SixtyCycle.fromName(first).next(index).name, month.segments.first().stage.snapshot.pillars.last().pillar) }
        }
    }

    @Test fun genuineThreeLayerSignalsIncreaseTimingWithoutChangingQualityDirectly() {
        val result = TopicEventEngine.analyze(facts(extras = listOf(EventPillar("大运", "壬子", EventLayer.DECADE), EventPillar("流年", "癸亥", EventLayer.YEAR), EventPillar("流月", "壬子", EventLayer.MONTH))))
        val hit = result.report(EventTopic.WEALTH).triggeredRules.first { it.ruleId == "timing-overlap" }
        assertEquals(0.0, hit.delta.quality, 0.0)
        assertTrue(hit.delta.activation > 0)
        listOf("大运", "流年", "流月").forEach { label -> assertTrue(hit.evidence.any { it.contains(label) }) }
    }

    @Test fun transitionYearIsSplitAndWeightedByActualDuration() = runBlocking {
        val transition = LocalDateTime.of(2026, 7, 1, 12, 30)
        val supplied = listOf(ExternalEventDecade("丙午", LocalDateTime.of(2000, 1, 1, 0, 0), transition), ExternalEventDecade("丁未", transition, LocalDateTime.of(2050, 1, 1, 0, 0)))
        val year = engine.analyze(request, 45, 45, supplied).years.single().analysis
        assertEquals(2, year.segments.size)
        assertEquals(transition, year.segments[0].endExclusive)
        assertEquals(transition, year.segments[1].start)
        val total = Duration.between(year.start, year.endExclusive).seconds.toDouble()
        EventTopic.entries.forEach { topic ->
            val weighted = year.segments.sumOf { Duration.between(it.start, it.endExclusive).seconds / total * it.stage.report(topic).compositeScore }
            assertEquals(weighted, year.report(topic).compositeScore, 0.00001)
            assertTrue(year.report(topic).triggeredRules.any { it.ruleId == "duration-weight" })
        }
    }

    @Test fun beforeFirstDecadeDoesNotForceFirstDecadeIntoYear() = runBlocking {
        val supplied = listOf(ExternalEventDecade("丙午", LocalDateTime.of(2000, 1, 1, 0, 0), LocalDateTime.of(2010, 1, 1, 0, 0)))
        val year = engine.analyze(request, 10, 10, supplied).years.single().analysis
        assertEquals("未起大运", year.segments.single().decadeLabel)
        assertFalse(year.segments.single().stage.snapshot.pillars.any { it.layer == EventLayer.DECADE })
    }

    @Test fun overlappingExternalDecadesAreRejected() {
        val span = ExternalEventDecade("丙午", LocalDateTime.of(2000, 1, 1, 0, 0), LocalDateTime.of(2010, 1, 1, 0, 0))
        assertThrows(IllegalArgumentException::class.java) { runBlocking { engine.analyze(request, 10, 10, listOf(span, span.copy(pillar = "丁未"))) } }
    }

    @Test fun timingRequiresAllThreeOuterLayersAndThemeSignals() {
        val noMonth = TopicEventEngine.analyze(facts(extras = listOf(EventPillar("大运", "丙午", EventLayer.DECADE), EventPillar("流年", "壬子", EventLayer.YEAR))))
        assertTrue(noMonth.reports.all { r -> r.triggeredRules.none { it.ruleId == "timing-overlap" } })
        val noWealth = TopicEventEngine.analyze(facts(listOf("乙卯", "乙卯", "乙卯", "乙卯"), listOf(EventPillar("大运", "乙卯", EventLayer.DECADE), EventPillar("流年", "乙卯", EventLayer.YEAR), EventPillar("流月", "丁卯", EventLayer.MONTH))))
        assertFalse(noWealth.report(EventTopic.WEALTH).triggeredRules.any { it.ruleId in setOf("timing-overlap", "theme-present") })
    }

    @Test fun userCancellationDoesNotReturnPartialLifeAsComplete() = runBlocking {
        var completed = false
        val job = launch(start = CoroutineStart.LAZY) { engine.analyze(request) { _, _ -> cancel() }; completed = true }
        job.start(); job.join()
        assertTrue(job.isCancelled)
        assertFalse(completed)
    }

    companion object {
        private val engine = LifeEventEngine()
        private val request = BaziRequest(LocalDate.of(1982, 9, 10), 6, 0, BaziGender.MALE)
        private val life by lazy { runBlocking { engine.analyze(request) } }
    }
}
