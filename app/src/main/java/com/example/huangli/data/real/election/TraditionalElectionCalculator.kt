package com.example.huangli.data.real.election

import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.domain.calculator.ElectionCalculator
import com.example.huangli.domain.model.*
import java.time.DayOfWeek
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class TraditionalElectionCalculator : ElectionCalculator {
    override suspend fun calculate(request: ElectionRequest, onProgress: (Int, Int) -> Unit): ElectionResult = withContext(Dispatchers.Default) {
        val natals = request.participants.map(NatalCompatibilityRules::prepare)
        val total = ChronoUnit.DAYS.between(request.startDate, request.endDate).toInt() + 1
        val days = buildList {
            repeat(total) { offset ->
                currentCoroutineContext().ensureActive()
                val date = request.startDate.plusDays(offset.toLong())
                if (!request.weekendsOnly || date.dayOfWeek in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) {
                    val slots = ElectionCalendarAdapter.intervals(date, request.startHour, request.endHour).map { (start, end) ->
                        currentCoroutineContext().ensureActive()
                        val targetTerm = request.effectiveTerm
                        val ruleSuffix = if (request.activity == ElectionActivity.CUSTOM) "CUSTOM:${targetTerm}" else request.activity.name
                        val facts = ElectionCalendarAdapter.snapshot(start)
                        val dayVerdict = ActivitySuitabilityRules.verdict(targetTerm, facts.dayYi, facts.dayJi)
                        val hourVerdict = ActivitySuitabilityRules.verdict(targetTerm, facts.hourYi, facts.hourJi)
                        val personal = NatalCompatibilityRules.compare(natals, facts.pillars)
                        val ordinaryGrade = ActivitySuitabilityRules.grade(dayVerdict, hourVerdict, facts.yellow, personal.hasClash, request.excludePersonalClashes)
                        val grade = if (personal.hasFourStrike) ElectionGrade.REJECTED else ordinaryGrade
                        ElectionSlot(
                            start, end, facts.pillars, facts.lunarText, facts.deity, facts.yellow, dayVerdict, hourVerdict, grade,
                            buildList {
                                add(ElectionEvidence("日${dayVerdict.displayName} · $targetTerm",
                                    "月柱${facts.pillars[1]} × 日柱${facts.pillars[2]}；日宜：${facts.dayYi.joinToString("、").ifBlank { "未列出" }}；日忌：${facts.dayJi.joinToString("、").ifBlank { "未列出" }}",
                                    "activity-day:$ruleSuffix", "Tyme4j 1.5.1 日宜忌表"))
                                add(ElectionEvidence("时${hourVerdict.displayName} · $targetTerm",
                                    "日柱${facts.pillars[2]} × 时柱${facts.pillars[3]}；时宜：${facts.hourYi.joinToString("、").ifBlank { "未列出" }}；时忌：${facts.hourJi.joinToString("、").ifBlank { "未列出" }}",
                                    "activity-hour:$ruleSuffix", "Tyme4j 1.5.1 时宜忌表"))
                                add(ElectionEvidence("时辰天神", "${facts.deity} · ${if (facts.yellow) "黄道" else "黑道"}；仅作辅助，不覆盖事项明确的忌。", "hour-path", "Tyme4j 1.5.1 十二天神"))
                                if (personal.hasFourStrike) add(ElectionEvidence("个人四击日 / 刑四墓", personal.notes.first { it.contains("四击") }, "personal-four-strike", "四击日（刑四墓）用户规则表 ${TraditionalPersonalRuleEngine.VERSION}"))
                                add(ElectionEvidence("${grade.displayName}的原因", gradeReason(dayVerdict, hourVerdict, facts.yellow, personal.hasClash, personal.hasFourStrike, request.excludePersonalClashes, natals.isNotEmpty()), "election-priority-1", "本 App 择日筛选规则"))
                                add(ElectionEvidence("时刻口径", "北京时间；按候选时刻立春换年、节令换月、23点换八字日。时间段包含开始时刻，不包含结束时刻。晚子时或交节当天可能与首页民用日资料不同。", "exact-time-1", "Tyme4j 1.5.1 SixtyCycleHour"))
                                if (natals.isNotEmpty()) add(ElectionEvidence("个人对照范围", "对照所选出生命盘的日时十神、六合、冲刑破害。未将大运或喜用神评分合成为个人择日分数。", "natal-relations-1", "本 App 原局关系对照表"))
                            }, personal.notes,
                        )
                    }
                    if (slots.isNotEmpty()) add(ElectionDayResult(date, slots))
                }
                onProgress(offset + 1, total)
            }
        }
        ElectionResult(request, days.sortedWith(compareBy<ElectionDayResult> { it.grade.ordinal }.thenBy { it.date }), total, ActivitySuitabilityRules.VERSION)
    }

    private fun gradeReason(day: ElectionVerdict, hour: ElectionVerdict, yellow: Boolean, clash: Boolean, fourStrike: Boolean, excludeClash: Boolean, personalChecked: Boolean): String = buildList {
        if (day == ElectionVerdict.AVOID) add("当日事项为忌或命中统括忌项，不能由吉时抵消")
        if (hour == ElectionVerdict.AVOID) add("此时事项为忌或命中统括忌项")
        if (fourStrike) add("所选命盘命中四击年或四击日，重大事项按个人规则排除")
        if (clash) add(if (excludeClash) "候选日时冲所选命盘的年支或日支，已按你的条件排除" else "候选日时冲所选命盘的年支或日支，不列为优先候选")
        if (day == ElectionVerdict.UNKNOWN) add("日表未列出此事项，未推断为宜")
        if (hour == ElectionVerdict.UNKNOWN) add("时表未列出此事项，未推断为宜")
        if (!yellow) add("时辰为黑道，只列备选或按其他冲突排除")
        if (day == ElectionVerdict.SUITABLE && hour == ElectionVerdict.SUITABLE && yellow && !clash && !fourStrike) {
            add("日、时均明确宜此事项，且时辰为黄道")
            if (personalChecked) add("所选命盘未命中年支、日支相冲")
        }
    }.joinToString("；")
}
