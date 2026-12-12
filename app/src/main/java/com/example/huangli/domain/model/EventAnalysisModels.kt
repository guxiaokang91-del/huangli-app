package com.example.huangli.domain.model

import java.time.LocalDateTime

enum class EventTopic(val displayName: String) {
    WEALTH("财运"),
    CAREER("官运"),
    MARRIAGE("婚姻"),
    ROMANCE("桃花"),
}
enum class EventLayer(val displayName: String) { NATAL("原局"), DECADE("大运"), YEAR("流年"), MONTH("流月") }
data class EventPillar(val label: String, val pillar: String, val layer: EventLayer)
data class EventDelta(val activation: Double = 0.0, val quality: Double = 0.0, val intensity: Double = 0.0, val stability: Double = 0.0)
data class EventRuleHit(val ruleId: String, val title: String, val evidence: List<String>, val delta: EventDelta)
data class EventMetric(val label: String, val score: Double, val basis: String)
data class EventReport(
    val eventType: EventTopic,
    val activationScore: Double,
    val qualityScore: Double,
    val intensityScore: Double,
    val stabilityScore: Double,
    val compositeScore: Double,
    val positiveReasons: List<String>,
    val negativeReasons: List<String>,
    val triggeredRules: List<EventRuleHit>,
    val metrics: List<EventMetric>,
    val summary: String,
)
data class EventRelation(val kind: String, val indices: List<Int>, val evidence: String)
data class DynamicEventSnapshot(
    val pillars: List<EventPillar>,
    val dayMaster: String,
    val elementPowers: Map<String, Double>,
    val tenGodPowers: Map<String, Double>,
    val strength: DayMasterStrengthResult,
    val useGod: BaziUseGodAnalysis,
    val relations: List<EventRelation>,
    val markers: List<String>,
)
data class EventStage(val snapshot: DynamicEventSnapshot, val reports: List<EventReport>) {
    fun report(topic: EventTopic) = reports.first { it.eventType == topic }
}
data class TimedEventStage(val start: LocalDateTime, val endExclusive: LocalDateTime, val decadeLabel: String, val stage: EventStage)
data class EventPeriodAnalysis(
    val label: String,
    val start: LocalDateTime,
    val endExclusive: LocalDateTime,
    val segments: List<TimedEventStage>,
    val reports: List<EventReport>,
) {
    fun report(topic: EventTopic) = reports.first { it.eventType == topic }
}
data class EventDecade(val pillar: String, val start: LocalDateTime, val endExclusive: LocalDateTime, val stage: EventStage)
data class LifeYearPoint(val year: Int, val age: Int, val analysis: EventPeriodAnalysis)
data class LifeWindow(val topic: EventTopic, val startYear: Int, val endYear: Int, val description: String)
data class LifeTrajectory(
    val request: BaziRequest,
    val ruleVersion: String,
    val natal: EventStage,
    val decades: List<EventDecade>,
    val years: List<LifeYearPoint>,
    val windows: List<LifeWindow>,
    val allYears: List<LifeYearPoint> = years,
)

/** 展示与下钻共用范围，交运边缘的大运仅展示与年度范围相交的部分。 */
fun LifeTrajectory.yearsInDecade(index: Int): List<LifeYearPoint> {
    val decade = decades.getOrNull(index) ?: return emptyList()
    return years.filter { it.analysis.start < decade.endExclusive && it.analysis.endExclusive > decade.start }
}

fun LifeTrajectory.visibleDecadeIndices(): List<Int> = decades.indices.filter { yearsInDecade(it).isNotEmpty() }

/** 可接受外部已排好的大运；必须给出明确起止时刻，且不重叠。 */
data class ExternalEventDecade(val pillar: String, val start: LocalDateTime, val endExclusive: LocalDateTime)
