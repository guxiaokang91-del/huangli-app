package com.example.huangli.data.real

import com.example.huangli.domain.model.AccountBalanceItem
import com.example.huangli.domain.model.CategoryBreakdownItem
import com.example.huangli.domain.model.CounterpartyBreakdownItem
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.LedgerPeriod
import com.example.huangli.domain.model.LedgerSettleStatus
import com.example.huangli.domain.model.LedgerSummary
import com.example.huangli.domain.model.PendingLedgerTotals
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object LedgerSummaryCalculator {

    private val chronologicalComparator = compareBy<LedgerEntry> { it.date }
        .thenBy { it.timeText.ifBlank { "00:00" } }
        .thenBy { it.createdAtEpochMillis }

    private val reverseChronologicalComparator = chronologicalComparator.reversed()

    fun calculate(
        entries: List<LedgerEntry>,
        anchor: LocalDate,
        period: LedgerPeriod,
        bookFilter: String? = null,
    ): LedgerSummary {
        val scoped = if (bookFilter.isNullOrBlank()) {
            entries
        } else {
            entries.filter { it.bookName.ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK } == bookFilter }
        }

        // Compute cumulative running balance across chronological history of the selected book(s)
        val runningMap = computeRunningBalances(scoped)

        val (start, end) = bounds(anchor, period)
        val matched = scoped
            .filter { !it.date.isBefore(start) && !it.date.isAfter(end) }
            .sortedWith(reverseChronologicalComparator)

        val incomeEntries = matched.filter { it.type == LedgerEntryType.INCOME }
        val expenseEntries = matched.filter { it.type == LedgerEntryType.EXPENSE }
        val transferEntries = matched.filter { it.type == LedgerEntryType.TRANSFER }
        val incomeCents = incomeEntries.sumOf { it.amountCents }
        val expenseCents = expenseEntries.sumOf { it.amountCents }
        val transferCents = transferEntries.sumOf { it.amountCents }

        return LedgerSummary(
            startDate = start,
            endDate = end,
            incomeCents = incomeCents,
            expenseCents = expenseCents,
            transferCents = transferCents,
            entries = matched,
            expenseBreakdown = buildBreakdown(expenseEntries, expenseCents),
            incomeBreakdown = buildBreakdown(incomeEntries, incomeCents),
            counterpartyBreakdown = buildCounterpartyBreakdown(matched),
            runningBalanceAfterById = runningMap,
        )
    }

    fun computeRunningBalances(entries: List<LedgerEntry>, openingCents: Long = 0L): Map<String, Long> {
        if (entries.isEmpty()) return emptyMap()
        val ordered = entries.sortedWith(chronologicalComparator)
        var running = openingCents
        val out = HashMap<String, Long>(ordered.size)
        for (entry in ordered) {
            when (entry.type) {
                LedgerEntryType.INCOME -> running += entry.amountCents
                LedgerEntryType.EXPENSE -> running -= entry.amountCents
                LedgerEntryType.TRANSFER -> Unit // Internal transfer keeps overall book balance unchanged
            }
            out[entry.id] = running
        }
        return out
    }

    fun calculateAccountBalances(
        entries: List<LedgerEntry>,
        initialBalances: Map<String, Long> = emptyMap(),
        defaultAccounts: List<String> = listOf("微信", "支付宝", "银行卡", "现金", "信用卡", "对公账户"),
    ): List<AccountBalanceItem> {
        data class AccMut(var inflow: Long = 0L, var outflow: Long = 0L, var count: Int = 0)

        val map = linkedMapOf<String, AccMut>()
        defaultAccounts.forEach { map[it] = AccMut() }
        initialBalances.keys.forEach { if (it.isNotBlank()) map.putIfAbsent(it, AccMut()) }

        for (entry in entries) {
            val src = entry.account.trim()
            val dst = entry.targetAccount.trim()
            when (entry.type) {
                LedgerEntryType.INCOME -> {
                    if (src.isNotBlank() && entry.settleStatus != LedgerSettleStatus.RECEIVABLE) {
                        val acc = map.getOrPut(src) { AccMut() }
                        acc.inflow += entry.amountCents
                        acc.count += 1
                    }
                }
                LedgerEntryType.EXPENSE -> {
                    if (src.isNotBlank() && entry.settleStatus != LedgerSettleStatus.PAYABLE) {
                        val acc = map.getOrPut(src) { AccMut() }
                        acc.outflow += entry.amountCents
                        acc.count += 1
                    }
                }
                LedgerEntryType.TRANSFER -> {
                    if (src.isNotBlank()) {
                        val accOut = map.getOrPut(src) { AccMut() }
                        accOut.outflow += entry.amountCents
                        accOut.count += 1
                    }
                    if (dst.isNotBlank()) {
                        val accIn = map.getOrPut(dst) { AccMut() }
                        accIn.inflow += entry.amountCents
                        accIn.count += 1
                    }
                }
            }
        }

        return map.map { (name, mut) ->
            val init = initialBalances[name] ?: 0L
            AccountBalanceItem(
                account = name,
                initialCents = init,
                inflowCents = mut.inflow,
                outflowCents = mut.outflow,
                balanceCents = init + mut.inflow - mut.outflow,
                txCount = mut.count,
            )
        }.filter { it.txCount > 0 || it.initialCents != 0L || it.account in defaultAccounts.take(4) }
    }

    fun calculatePendingLedger(entries: List<LedgerEntry>, bookFilter: String? = null): PendingLedgerTotals {
        val scoped = if (bookFilter.isNullOrBlank()) {
            entries
        } else {
            entries.filter { it.bookName.ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK } == bookFilter }
        }
        val pending = scoped
            .filter { it.settleStatus != LedgerSettleStatus.SETTLED }
            .sortedWith(reverseChronologicalComparator)
        val receivable = pending.filter { it.settleStatus == LedgerSettleStatus.RECEIVABLE }.sumOf { it.amountCents }
        val payable = pending.filter { it.settleStatus == LedgerSettleStatus.PAYABLE }.sumOf { it.amountCents }
        val reimbursable = pending.filter { it.settleStatus == LedgerSettleStatus.REIMBURSABLE }.sumOf { it.amountCents }
        return PendingLedgerTotals(
            receivableCents = receivable,
            payableCents = payable,
            reimbursableCents = reimbursable,
            items = pending,
        )
    }

    private fun buildBreakdown(items: List<LedgerEntry>, totalCents: Long): List<CategoryBreakdownItem> {
        if (items.isEmpty() || totalCents <= 0L) return emptyList()
        return items
            .groupBy { it.category.trim().ifBlank { "其他" } }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amountCents }
                CategoryBreakdownItem(
                    category = cat,
                    amountCents = sum,
                    count = list.size,
                    ratio = (sum.toDouble() / totalCents.toDouble()).toFloat().coerceIn(0f, 1f),
                )
            }
            .sortedByDescending { it.amountCents }
    }

    private fun buildCounterpartyBreakdown(items: List<LedgerEntry>): List<CounterpartyBreakdownItem> {
        val withParty = items.filter { it.counterparty.isNotBlank() && it.type != LedgerEntryType.TRANSFER }
        if (withParty.isEmpty()) return emptyList()
        return withParty
            .groupBy { it.counterparty.trim() }
            .map { (party, list) ->
                CounterpartyBreakdownItem(
                    counterparty = party,
                    incomeCents = list.filter { it.type == LedgerEntryType.INCOME }.sumOf { it.amountCents },
                    expenseCents = list.filter { it.type == LedgerEntryType.EXPENSE }.sumOf { it.amountCents },
                    txCount = list.size,
                )
            }
            .sortedByDescending { it.incomeCents + it.expenseCents }
    }

    fun shiftAnchor(anchor: LocalDate, period: LedgerPeriod, delta: Long): LocalDate = when (period) {
        LedgerPeriod.DAY -> anchor.plusDays(delta)
        LedgerPeriod.WEEK -> anchor.plusWeeks(delta)
        LedgerPeriod.MONTH -> anchor.plusMonths(delta)
        LedgerPeriod.QUARTER -> anchor.plusMonths(delta * 3)
        LedgerPeriod.YEAR -> anchor.plusYears(delta)
    }

    fun bounds(anchor: LocalDate, period: LedgerPeriod): Pair<LocalDate, LocalDate> = when (period) {
        LedgerPeriod.DAY -> anchor to anchor
        LedgerPeriod.WEEK -> {
            val start = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            start to start.plusDays(6)
        }
        LedgerPeriod.MONTH -> anchor.withDayOfMonth(1) to anchor.withDayOfMonth(anchor.lengthOfMonth())
        LedgerPeriod.QUARTER -> {
            val firstMonth = ((anchor.monthValue - 1) / 3) * 3 + 1
            val start = LocalDate.of(anchor.year, firstMonth, 1)
            start to start.plusMonths(3).minusDays(1)
        }
        LedgerPeriod.YEAR -> LocalDate.of(anchor.year, 1, 1) to LocalDate.of(anchor.year, 12, 31)
    }
}
