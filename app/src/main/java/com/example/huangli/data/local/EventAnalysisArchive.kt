package com.example.huangli.data.local

import android.content.Context
import android.util.AtomicFile
import com.example.huangli.domain.model.*
import com.example.huangli.data.real.events.DirectForecastEngine
import com.example.huangli.data.real.events.EventNarrator
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** 保存最近一次计算的完整规则结果到应用私有目录，不上传、不生成额外断语。 */
class EventAnalysisArchive(context: Context) {
    private val directory = context.applicationContext.filesDir
    suspend fun save(life: LifeTrajectory) = write("life-events-latest.json", JSONObject()
        .put("rule_version", life.ruleVersion).put("birth", life.request.toString())
        .put("natal", stage(life.natal))
        .put("decades", array(life.decades.map { JSONObject().put("pillar", it.pillar).put("start", it.start).put("end_exclusive", it.endExclusive).put("stage", stage(it.stage)) }))
        .put("years", array(life.years.map { JSONObject().put("age", it.age).put("year", it.year).put("analysis", period(it.analysis, EventLayer.YEAR)) }))
        .put("all_decade_years", array(life.allYears.map { JSONObject().put("age", it.age).put("year", it.year).put("analysis", period(it.analysis, EventLayer.YEAR)) }))
        .put("windows", array(life.windows.map { JSONObject().put("event_type", it.topic.name).put("start_year", it.startYear).put("end_year", it.endYear).put("text", it.description) })))

    suspend fun saveMonths(life: LifeTrajectory, year: Int, months: List<EventPeriodAnalysis>) = write("life-events-months-latest.json", JSONObject()
        .put("rule_version", life.ruleVersion).put("birth", life.request.toString()).put("year", year)
        .put("months", array(months.map { period(it, EventLayer.MONTH) })))

    private suspend fun write(name: String, json: JSONObject) = withContext(Dispatchers.IO) {
        synchronized(writeLock) {
            val file = AtomicFile(File(directory, name))
            val stream = file.startWrite()
            try { stream.write(json.toString().toByteArray(Charsets.UTF_8)); file.finishWrite(stream) }
            catch (error: Exception) { file.failWrite(stream); throw error }
        }
    }

    private fun period(value: EventPeriodAnalysis, layer: EventLayer) = JSONObject().put("label", value.label).put("start", value.start).put("end_exclusive", value.endExclusive)
        .put("reports", array(value.reports.map(::report)))
        .put("direct_readings", array(value.reports.map { report ->
            val direct = DirectForecastEngine.forecast(report, layer)
            JSONObject().put("event_type", report.eventType.name).put("headline", direct.headline).put("detail", direct.detail)
                .put("tone", direct.tone.name).put("reasons", array(direct.reasons))
        }))
        .put("segments", array(value.segments.map {
            JSONObject().put("start", it.start).put("end_exclusive", it.endExclusive).put("decade", it.decadeLabel).put("stage", stage(it.stage))
        }))

    private fun stage(value: EventStage) = JSONObject().put("reports", array(value.reports.map(::report))).put("snapshot", with(value.snapshot) {
        JSONObject().put("day_master", dayMaster).put("pillars", array(pillars.map { JSONObject().put("label", it.label).put("pillar", it.pillar).put("layer", it.layer.name) }))
            .put("element_powers", JSONObject(elementPowers)).put("ten_god_powers", JSONObject(tenGodPowers))
            .put("strength", JSONObject().put("level", strength.level.name).put("index", strength.weightedIndex)
                .put("effective_support", strength.effectiveSupportPower).put("effective_adverse", strength.effectiveAdversePower)
                .put("balance_direction", strength.balanceDirection).put("balance_entry_amount", strength.balanceEntryAmount)
                .put("balance_center_amount", strength.balanceCenterAmount).put("balance_entry_percent", strength.balanceEntryPercent)
                .put("de_ling", strength.deLing).put("de_di", strength.deDi).put("de_zhu", strength.deZhu).put("has_root", strength.hasRoot)
                .put("strong_roots", strength.strongRootCount).put("weak_roots", strength.weakRootCount).put("root_text", strength.rootText).put("evidence", array(strength.evidence)))
            .put("use_god", JSONObject().put("use", useGod.comprehensiveUseGod).put("joy", useGod.comprehensiveJoyGod)
                .put("follow", useGod.followPattern).put("follow_evidence", array(useGod.followEvidence))
                .put("fuyi", useGod.fuyiUseGod).put("fuyi_reason", useGod.fuyiReason).put("tiaohou", useGod.tiaohouPrimary).put("tiaohou_reason", useGod.tiaohouReason)
                .put("tongguan", useGod.tongguanUseGod).put("tongguan_reason", useGod.tongguanReason)
                .put("ranking", array(useGod.ranking.map { JSONObject().put("element", it.element).put("role", it.role).put("score", it.score).put("explanation", it.explanation).put("penalties", array(it.penalties)) })))
            .put("relations", array(relations.map { JSONObject().put("kind", it.kind).put("indices", array(it.indices)).put("evidence", it.evidence) })).put("markers", array(markers))
    })

    private fun report(value: EventReport) = with(value) {
        val reading = EventNarrator.read(value)
        JSONObject().put("event_type", eventType.name).put("activation_score", activationScore).put("quality_score", qualityScore)
            .put("intensity_score", intensityScore).put("stability_score", stabilityScore).put("composite_score", compositeScore)
            .put("positive_reasons", array(positiveReasons)).put("negative_reasons", array(negativeReasons)).put("summary", summary)
            .put("reading", JSONObject().put("headline", reading.headline)
                .put("reasons", array(reading.reasons.map { JSONObject().put("rule_ids", array(it.ruleIds)).put("text", it.text).put("sources", array(it.sources)) })))
            .put("metrics", array(metrics.map { JSONObject().put("label", it.label).put("score", it.score).put("basis", it.basis) }))
            .put("triggered_rules", array(triggeredRules.map { JSONObject().put("rule_id", it.ruleId).put("title", it.title).put("evidence", array(it.evidence))
                .put("activation_delta", it.delta.activation).put("quality_delta", it.delta.quality).put("intensity_delta", it.delta.intensity).put("stability_delta", it.delta.stability) }))
    }
    private fun array(values: List<*>) = JSONArray().apply { values.forEach { put(it) } }
    private companion object { val writeLock = Any() }
}
