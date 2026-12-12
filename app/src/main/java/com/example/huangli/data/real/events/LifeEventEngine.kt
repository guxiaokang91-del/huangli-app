package com.example.huangli.data.real.events

import com.example.huangli.data.real.BaziProfileAnalyzer
import com.example.huangli.domain.model.*
import com.tyme.eightchar.ChildLimit
import com.tyme.enums.Gender
import com.tyme.solar.SolarTerm
import com.tyme.solar.SolarTime
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class LifeEventEngine {
    private data class Prepared(val natal: List<EventPillar>, val gender: BaziGender, val pattern: BaziPattern, val birthYear: Int)

    suspend fun analyze(request: BaziRequest, startAge: Int = DEFAULT_START_AGE, endAge: Int = DEFAULT_END_AGE, externalDecades: List<ExternalEventDecade>? = null,
        topics: Set<EventTopic> = EventTopic.entries.toSet(),
        onProgress: (Int, Int) -> Unit = { _, _ -> }): LifeTrajectory = withContext(Dispatchers.Default) {
        require(startAge in 1..100 && endAge in startAge..100)
        require(topics.isNotEmpty()) { "至少选择一个测算主题" }
        val prepared = prepare(request)
        val cache = mutableMapOf<List<EventPillar>, EventStage>()
        val natal = stage(prepared, emptyList(), cache, topics)
        val spans = externalDecades ?: generatedDecades(request)
        require(spans.isNotEmpty()) { "大运资料不能为空" }
        spans.forEach { require(it.start < it.endExclusive); com.tyme.sixtycycle.SixtyCycle.fromName(it.pillar) }
        val sorted = spans.sortedBy { it.start }
        require(sorted.zipWithNext().all { (a, b) -> a.endExclusive <= b.start }) { "大运时间不能重叠" }
        val decades = sorted.map { d ->
            currentCoroutineContext().ensureActive()
            EventDecade(d.pillar, d.start, d.endExclusive, stage(prepared, listOf(EventPillar("大运", d.pillar, EventLayer.DECADE)), cache, topics))
        }
        val requestedYears = (startAge..endAge).map { prepared.birthYear + it - 1 }
        // 保留大运时间轴供交运归属使用；只计算请求年龄内的年度，不暗中扩算至百岁。
        val targetYears = requestedYears
        val total = targetYears.size
        val allYears = targetYears.mapIndexed { index, year ->
            currentCoroutineContext().ensureActive()
            val age = year - prepared.birthYear + 1
            val start = yearStart(year)
            val end = yearStart(year + 1)
            val result = LifeYearPoint(year, age, period(prepared, decades, start, end, "${year}年 · ${age}虚岁", false, cache, topics))
            onProgress(index + 1, total)
            result
        }
        val years = allYears.filter { it.age in startAge..endAge }
        LifeTrajectory(request, EventRuleConfig.VERSION, natal, decades, years, windows(years, topics), years)
    }

    suspend fun months(trajectory: LifeTrajectory, year: Int): List<EventPeriodAnalysis> = withContext(Dispatchers.Default) {
        require(trajectory.years.any { it.year == year }) { "目标年不在已计算范围内" }
        val topics = trajectory.natal.reports.map { it.eventType }.toSet()
        require(topics.isNotEmpty()) { "人生分析缺少测算主题" }
        val prepared = prepare(trajectory.request)
        val cache = mutableMapOf<List<EventPillar>, EventStage>()
        val term = SolarTerm.fromName(year, "立春")
        (0..11).map { index ->
            currentCoroutineContext().ensureActive()
            val first = term.next(index * 2)
            val next = term.next(index * 2 + 2)
            val start = first.julianDay.solarTime.toLocal()
            val end = next.julianDay.solarTime.toLocal()
            val monthPillar = start.toSolar().sixtyCycleHour.eightChar.month.name
            period(prepared, trajectory.decades, start, end, "${first.name} · $monthPillar 月", true, cache, topics)
        }
    }

    private fun prepare(request: BaziRequest): Prepared {
        require(request.zoneId == ZoneId.of("Asia/Shanghai"))
        val birth = request.birthDate.atTime(request.birthHour, request.birthMinute)
        val eight = birth.toSolar().sixtyCycleHour.eightChar
        val cycles = listOf(eight.year, eight.month, eight.day, eight.hour)
        return Prepared(cycles.mapIndexed { index, cycle -> EventPillar(listOf("年", "月", "日", "时")[index], cycle.name, EventLayer.NATAL) },
            request.gender, BaziProfileAnalyzer.analyze(cycles, eight.day.heavenStem).pattern,
            if (birth < yearStart(birth.year)) birth.year - 1 else birth.year)
    }

    private fun generatedDecades(request: BaziRequest): List<ExternalEventDecade> {
        val child = ChildLimit.fromSolarTime(request.birthDate.atTime(request.birthHour, request.birthMinute).toSolar(), if (request.gender == BaziGender.MALE) Gender.MAN else Gender.WOMAN)
        val first = child.endTime.toLocal()
        return List(10) { index -> ExternalEventDecade(child.startDecadeFortune.next(index).sixtyCycle.name, first.plusYears(index * 10L), first.plusYears((index + 1) * 10L)) }
    }

    private fun stage(prepared: Prepared, extras: List<EventPillar>, cache: MutableMap<List<EventPillar>, EventStage>, topics: Set<EventTopic>): EventStage =
        cache.getOrPut(extras) {
            val parent = if (extras.isEmpty()) null else stage(prepared, extras.dropLast(1), cache, topics)
            TopicEventEngine.analyze(DynamicEventEngine.analyze(prepared.natal, prepared.gender, prepared.pattern, extras), parent, topics)
        }

    private suspend fun period(prepared: Prepared, decades: List<EventDecade>, start: LocalDateTime, end: LocalDateTime, label: String,
        withMonth: Boolean, cache: MutableMap<List<EventPillar>, EventStage>, topics: Set<EventTopic>): EventPeriodAnalysis {
        val boundaries = (listOf(start, end) + decades.flatMap { listOf(it.start, it.endExclusive) }.filter { it > start && it < end }).distinct().sorted()
        val segments = boundaries.zipWithNext().map { (from, to) ->
            currentCoroutineContext().ensureActive()
            val decade = decades.firstOrNull { from >= it.start && from < it.endExclusive }
            val cycles = from.toSolar().sixtyCycleHour.eightChar
            val extras = listOfNotNull(decade?.let { EventPillar("大运", it.pillar, EventLayer.DECADE) }) +
                EventPillar("流年", cycles.year.name, EventLayer.YEAR) +
                if (withMonth) listOf(EventPillar("流月", cycles.month.name, EventLayer.MONTH)) else emptyList()
            TimedEventStage(from, to, decade?.pillar ?: if (from < decades.first().start) "未起大运" else "该时段未提供大运", stage(prepared, extras, cache, topics))
        }
        return EventPeriodAnalysis(label, start, end, segments, aggregate(segments, topics))
    }

    private fun aggregate(segments: List<TimedEventStage>, topics: Set<EventTopic>): List<EventReport> {
        if (segments.size == 1) return segments.single().stage.reports
        val total = segments.sumOf { Duration.between(it.start, it.endExclusive).seconds }.toDouble()
        return EventTopic.entries.filter(topics::contains).map { topic ->
            val weights = segments.map { Duration.between(it.start, it.endExclusive).seconds / total }
            fun sum(value: (EventReport) -> Double) = segments.indices.sumOf { value(segments[it].stage.report(topic)) * weights[it] }
            val hits = segments.flatMapIndexed { index, segment ->
                segment.stage.report(topic).triggeredRules.map { hit ->
                    val w = weights[index]
                    hit.copy(ruleId = "segment-$index:${hit.ruleId}", evidence = listOf("${segment.start} 至 ${segment.endExclusive}，大运${segment.decadeLabel}，时间权重${"%.4f".format(w)}") + hit.evidence,
                        delta = EventDelta(hit.delta.activation * w, hit.delta.quality * w, hit.delta.intensity * w, hit.delta.stability * w))
                }
            } + EventRuleHit("duration-weight", "交运分段后按实际持续秒数加权，不重复叠加整年", segments.map { "${it.start} 至 ${it.endExclusive}：${it.decadeLabel}" }, EventDelta())
            val godPowers = segments.flatMap { it.stage.snapshot.tenGodPowers.keys }.distinct().associateWith { god -> segments.indices.sumOf { segments[it].stage.snapshot.tenGodPowers.getOrDefault(god, 0.0) * weights[it] } }
            TopicEventEngine.report(topic, sum { it.activationScore }, sum { it.qualityScore }, sum { it.intensityScore }, sum { it.stabilityScore }, hits, godPowers)
        }
    }

    private fun windows(years: List<LifeYearPoint>, topics: Set<EventTopic>): List<LifeWindow> = EventTopic.entries.filter(topics::contains).flatMap { topic ->
        val result = mutableListOf<LifeWindow>()
        fun category(point: LifeYearPoint): String? {
            val r = point.analysis.report(topic)
            return when {
                r.stabilityScore < EventRuleConfig.lowStability || r.compositeScore >= EventRuleConfig.highScore ||
                    r.activationScore >= EventRuleConfig.highActivation || r.qualityScore <= 100 - EventRuleConfig.highScore -> EventNarrator.headline(r)
                else -> null
            }
        }
        var run = mutableListOf<LifeYearPoint>()
        fun flush() {
            if (run.size >= EventRuleConfig.minimumWindowYears) result += LifeWindow(topic, run.first().year, run.last().year, category(run.first())!!)
            run = mutableListOf()
        }
        years.forEach { point ->
            val c = category(point)
            if (c == null || run.isNotEmpty() && category(run.last()) != c) flush()
            if (c != null) run += point
        }
        flush()
        result
    }

    companion object {
        const val DEFAULT_START_AGE = 20
        const val DEFAULT_END_AGE = 60
        fun yearStart(year: Int): LocalDateTime = SolarTerm.fromName(year, "立春").julianDay.solarTime.toLocal()
    }
}

internal fun LocalDateTime.toSolar(): SolarTime = SolarTime.fromYmdHms(year, monthValue, dayOfMonth, hour, minute, second)
internal fun SolarTime.toLocal(): LocalDateTime = LocalDateTime.of(year, month, day, hour, minute, second)
