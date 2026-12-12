package com.example.huangli.data.real

import com.example.huangli.domain.calculator.CalculationContext
import com.example.huangli.domain.calculator.CalendarCalculator
import com.example.huangli.domain.calculator.YijiRuleEngine
import com.example.huangli.domain.calculator.HourShenshaRuleEngine
import com.example.huangli.domain.model.AlmanacDay
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.model.AlmanacMetadata
import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.repository.AlmanacRepository
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CalculatedAlmanacRepository(
    private val calendarCalculator: CalendarCalculator,
    private val yijiRuleEngine: YijiRuleEngine,
    private val hourShenshaRuleEngine: HourShenshaRuleEngine,
    private val calculationContext: CalculationContext = CalculationContext(),
) : AlmanacRepository {
    private val factsCache = ConcurrentHashMap<LocalDate, CalendarFacts>()
    private val dayCache = ConcurrentHashMap<LocalDate, AlmanacDay>()
    private val monthCache = ConcurrentHashMap<YearMonth, List<AlmanacDaySummary>>()

    override suspend fun getDay(date: LocalDate): AlmanacDay = withContext(Dispatchers.Default) {
        dayCache.computeIfAbsent(date) {
            val facts = factsFor(date)
            val yiji = yijiRuleEngine.evaluate(facts)
            val hourShensha = hourShenshaRuleEngine.evaluate(facts)
            AlmanacDay(
                date = facts.date,
                lunarDate = facts.lunarDate,
                ganzhi = facts.ganzhi,
                zodiac = facts.zodiac,
                solarTerm = facts.solarTerm,
                festivals = facts.festivals,
                taoFestivals = facts.taoFestivals,
                buddhistFestivals = facts.buddhistFestivals,
                details = facts.details,
                yiji = yiji,
                clash = facts.clash,
                shaDirection = facts.shaDirection,
                pengZu = facts.pengZu,
                luckyDirections = facts.luckyDirections,
                hours = facts.hours,
                hourShensha = hourShensha,
                metadata = AlmanacMetadata(
                    sourceName = calendarCalculator.metadata.providerName,
                    algorithmVersion = calendarCalculator.metadata.version,
                    ruleSetVersion = yiji.metadata.ruleSetId,
                    isMockData = false,
                    sourceUrl = calendarCalculator.metadata.sourceUrl,
                    calendarBasis = calendarCalculator.metadata.basis,
                    license = calendarCalculator.metadata.license,
                    notice = yiji.metadata.caveat,
                ),
            )
        }
    }

    override suspend fun getMonth(month: YearMonth): List<AlmanacDaySummary> =
        withContext(Dispatchers.Default) {
            monthCache.computeIfAbsent(month) {
                (1..month.lengthOfMonth()).map { dayOfMonth ->
                    calendarCalculator.calculateSummary(month.atDay(dayOfMonth), calculationContext)
                }
            }
        }

    private fun factsFor(date: LocalDate): CalendarFacts =
        factsCache.computeIfAbsent(date) { calendarCalculator.calculate(it, calculationContext) }
}
