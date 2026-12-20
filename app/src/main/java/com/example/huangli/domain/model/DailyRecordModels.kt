package com.example.huangli.domain.model

import com.tyme.lunar.LunarDay
import com.tyme.lunar.LunarMonth
import com.tyme.lunar.LunarYear
import com.tyme.solar.SolarDay
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

enum class NoteRepeatMode(val displayName: String) {
    NONE("单次"),
    MONTHLY("每月固定日"),
    WEEKLY("每周同日"),
    DAILY("每天"),
    YEARLY("每年同日"),
    LUNAR_YEARLY("每年农历同日"),
    LUNAR_MONTHLY("每月农历同日"),
}

data class CalendarNote(
    val id: String,
    val date: LocalDate,
    val title: String,
    val content: String = "",
    val tag: String = "日常",
    val reminderAtEpochMillis: Long? = null,
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false,
    val seriesId: String? = null,
    val repeatRuleLabel: String = "",
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
)

object NoteBatchGenerator {

    fun generateDates(
        anchorDate: LocalDate,
        mode: NoteRepeatMode,
        count: Int,
        monthlyDayOfMonth: Int = anchorDate.dayOfMonth,
    ): List<LocalDate> {
        val safeCount = count.coerceIn(1, 120)
        return when (mode) {
            NoteRepeatMode.NONE -> listOf(anchorDate)
            NoteRepeatMode.DAILY -> (0 until safeCount).map { anchorDate.plusDays(it.toLong()) }
            NoteRepeatMode.WEEKLY -> (0 until safeCount).map { anchorDate.plusWeeks(it.toLong()) }
            NoteRepeatMode.YEARLY -> (0 until safeCount).map { anchorDate.plusYears(it.toLong()) }
            NoteRepeatMode.MONTHLY -> {
                val clampedDay = monthlyDayOfMonth.coerceIn(1, 31)
                val baseYm = YearMonth.from(anchorDate)
                val candidateInBase = baseYm.atDay(minOf(clampedDay, baseYm.lengthOfMonth()))
                val startYm = if (candidateInBase.isBefore(anchorDate)) baseYm.plusMonths(1) else baseYm
                (0 until safeCount).map { idx ->
                    val ym = startYm.plusMonths(idx.toLong())
                    ym.atDay(minOf(clampedDay, ym.lengthOfMonth()))
                }
            }
            NoteRepeatMode.LUNAR_YEARLY -> {
                val baseLunar = SolarDay.fromYmd(anchorDate.year, anchorDate.monthValue, anchorDate.dayOfMonth).lunarDay
                val baseMonth = baseLunar.lunarMonth.month
                val wantLeap = baseLunar.lunarMonth.isLeap
                val baseDay = baseLunar.day
                (0 until safeCount).mapNotNull { idx ->
                    val targetYear = (baseLunar.year + idx).coerceAtMost(2099)
                    runCatching {
                        val leap = LunarYear.fromYear(targetYear).leapMonth
                        val signedMonth = if (wantLeap && leap == baseMonth) -baseMonth else baseMonth
                        val lm = LunarMonth.fromYm(targetYear, signedMonth)
                        val clampedDay = minOf(baseDay, lm.dayCount)
                        val sd = LunarDay.fromYmd(targetYear, signedMonth, clampedDay).solarDay
                        LocalDate.of(sd.year, sd.month, sd.day)
                    }.getOrNull()
                }
            }
            NoteRepeatMode.LUNAR_MONTHLY -> {
                val baseLunar = SolarDay.fromYmd(anchorDate.year, anchorDate.monthValue, anchorDate.dayOfMonth).lunarDay
                val baseDay = baseLunar.day
                var currentMonth = baseLunar.lunarMonth
                buildList {
                    repeat(safeCount) {
                        runCatching {
                            val clampedDay = minOf(baseDay, currentMonth.dayCount)
                            val sd = LunarDay.fromYmd(currentMonth.year, currentMonth.monthWithLeap, clampedDay).solarDay
                            add(LocalDate.of(sd.year, sd.month, sd.day))
                            currentMonth = currentMonth.next(1)
                        }
                    }
                }
            }
        }
    }

    fun buildRuleLabel(
        mode: NoteRepeatMode,
        anchorDate: LocalDate,
        monthlyDayOfMonth: Int = anchorDate.dayOfMonth,
    ): String = when (mode) {
        NoteRepeatMode.NONE -> ""
        NoteRepeatMode.MONTHLY -> "每月${monthlyDayOfMonth.coerceIn(1, 31)}日"
        NoteRepeatMode.WEEKLY -> when (anchorDate.dayOfWeek) {
            DayOfWeek.MONDAY -> "每周一"
            DayOfWeek.TUESDAY -> "每周二"
            DayOfWeek.WEDNESDAY -> "每周三"
            DayOfWeek.THURSDAY -> "每周四"
            DayOfWeek.FRIDAY -> "每周五"
            DayOfWeek.SATURDAY -> "每周六"
            DayOfWeek.SUNDAY -> "每周日"
        }
        NoteRepeatMode.DAILY -> "每天"
        NoteRepeatMode.YEARLY -> "每年${anchorDate.monthValue}月${anchorDate.dayOfMonth}日"
        NoteRepeatMode.LUNAR_YEARLY -> {
            val l = SolarDay.fromYmd(anchorDate.year, anchorDate.monthValue, anchorDate.dayOfMonth).lunarDay
            val mName = (if (l.lunarMonth.isLeap) "闰" else "") + l.lunarMonth.name
            "每年农历${mName}${l.name}"
        }
        NoteRepeatMode.LUNAR_MONTHLY -> {
            val l = SolarDay.fromYmd(anchorDate.year, anchorDate.monthValue, anchorDate.dayOfMonth).lunarDay
            "每月农历${l.name}"
        }
    }

    fun formatLunarShort(date: LocalDate): String = runCatching {
        val l = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth).lunarDay
        val mName = (if (l.lunarMonth.isLeap) "闰" else "") + l.lunarMonth.name
        "农历${mName}${l.name}"
    }.getOrDefault("")
}

enum class LedgerEntryType(val displayName: String) {
    EXPENSE("支出"),
    INCOME("收入"),
    TRANSFER("转账"),
}

enum class LedgerSettleStatus(val displayName: String) {
    SETTLED("已结清"),
    RECEIVABLE("待收款"),
    PAYABLE("待付款"),
    REIMBURSABLE("待报销"),
}

data class LedgerEntry(
    val id: String,
    val date: LocalDate,
    val type: LedgerEntryType,
    val amountCents: Long,
    val category: String,
    val note: String = "",
    val account: String = "",
    val targetAccount: String = "",
    val bookName: String = DEFAULT_LEDGER_BOOK,
    val timeText: String = "",
    val counterparty: String = "",
    val projectTag: String = "",
    val voucherNo: String = "",
    val localVoucherPhoto: String = "",
    val settleStatus: LedgerSettleStatus = LedgerSettleStatus.SETTLED,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        const val DEFAULT_LEDGER_BOOK = "日常账本"
        val PRESET_LEDGER_BOOKS = listOf("日常账本", "家庭台账", "生意经营", "人情礼簿")
    }
}

object LedgerAmountParser {
    /**
     * Parses a decimal amount or simple +/- expression (e.g. "35+12.5-2") into positive cents.
     */
    fun parseToCents(raw: String): Long? {
        val cleaned = raw.replace(" ", "").replace("＋", "+").replace("－", "-")
        if (cleaned.isEmpty()) return null
        return runCatching {
            var total = BigDecimal.ZERO
            var idx = 0
            var sign = 1
            if (cleaned[0] == '+') {
                idx = 1
            } else if (cleaned[0] == '-') {
                return null
            }
            val token = StringBuilder()
            while (idx <= cleaned.length) {
                val ch = if (idx < cleaned.length) cleaned[idx] else '+'
                if (ch == '+' || ch == '-') {
                    val partStr = token.toString()
                    if (partStr.isEmpty() || partStr == ".") return null
                    val part = BigDecimal(partStr)
                    total = if (sign > 0) total.add(part) else total.subtract(part)
                    token.setLength(0)
                    sign = if (ch == '+') 1 else -1
                } else if (ch.isDigit() || ch == '.') {
                    token.append(ch)
                } else {
                    return null
                }
                idx++
            }
            val cents = total.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
            cents.takeIf { it > 0L }
        }.getOrNull()
    }
}

enum class LedgerCurrency(
    val code: String,
    val symbol: String,
    val nameZh: String,
    val nameEn: String,
    val defaultDecimals: Int = 2,
    val symbolSuffix: Boolean = false,
) {
    CNY("CNY", "¥", "人民币", "Chinese Yuan"),
    USD("USD", "$", "美元", "US Dollar"),
    EUR("EUR", "€", "欧元", "Euro"),
    GBP("GBP", "£", "英镑", "British Pound"),
    HKD("HKD", "HK$", "港币", "Hong Kong Dollar"),
    TWD("TWD", "NT$", "新台币", "New Taiwan Dollar", defaultDecimals = 0),
    MOP("MOP", "MOP$", "澳门元", "Macanese Pataca"),
    SGD("SGD", "S$", "新加坡元", "Singapore Dollar"),
    MYR("MYR", "RM", "马来西亚林吉特", "Malaysian Ringgit"),
    JPY("JPY", "JP¥", "日元", "Japanese Yen", defaultDecimals = 0),
    KRW("KRW", "₩", "韩元", "South Korean Won", defaultDecimals = 0),
    THB("THB", "฿", "泰铢", "Thai Baht"),
    VND("VND", "₫", "越南盾", "Vietnamese Dong", defaultDecimals = 0, symbolSuffix = true),
    IDR("IDR", "Rp", "印尼盾", "Indonesian Rupiah", defaultDecimals = 0),
    PHP("PHP", "₱", "菲律宾比索", "Philippine Peso"),
    INR("INR", "₹", "印度卢比", "Indian Rupee"),
    AUD("AUD", "A$", "澳元", "Australian Dollar"),
    CAD("CAD", "CA$", "加元", "Canadian Dollar"),
    CHF("CHF", "CHF ", "瑞士法郎", "Swiss Franc"),
    AED("AED", "AED ", "阿联酋迪拉姆", "UAE Dirham");

    val cleanSymbol: String get() = symbol.trim()

    fun formatCents(cents: Long): String {
        val absCents = kotlin.math.abs(cents)
        val showDecimals = if (defaultDecimals == 0 && absCents % 100L == 0L) 0 else 2
        val numberPart = if (showDecimals == 0) {
            "%,d".format(Locale.US, absCents / 100L)
        } else {
            "%,.2f".format(Locale.US, absCents / 100.0)
        }
        val formatted = if (symbolSuffix) "$numberPart$symbol" else "$symbol$numberPart"
        return if (cents < 0L) "−$formatted" else formatted
    }

    companion object {
        fun fromCode(raw: String?): LedgerCurrency =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: CNY
    }
}

data class DailyRecordsState(
    val notes: List<CalendarNote> = emptyList(),
    val ledgerEntries: List<LedgerEntry> = emptyList(),
    val monthlyBudgetCents: Long = 0L,
    val customLedgerBooks: List<String> = emptyList(),
    val initialAccountBalances: Map<String, Long> = emptyMap(),
    val ledgerCurrency: LedgerCurrency = LedgerCurrency.CNY,
) {
    val allLedgerBooks: List<String>
        get() = (LedgerEntry.PRESET_LEDGER_BOOKS + customLedgerBooks + ledgerEntries.map { it.bookName.ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK } })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
}

enum class LedgerPeriod(val displayName: String) {
    DAY("日"),
    WEEK("周"),
    MONTH("月"),
    QUARTER("季度"),
    YEAR("年"),
}

data class CategoryBreakdownItem(
    val category: String,
    val amountCents: Long,
    val count: Int,
    val ratio: Float,
)

data class AccountBalanceItem(
    val account: String,
    val initialCents: Long,
    val inflowCents: Long,
    val outflowCents: Long,
    val balanceCents: Long,
    val txCount: Int,
)

data class CounterpartyBreakdownItem(
    val counterparty: String,
    val incomeCents: Long,
    val expenseCents: Long,
    val txCount: Int,
) {
    val netCents: Long get() = incomeCents - expenseCents
}

data class PendingLedgerTotals(
    val receivableCents: Long,
    val payableCents: Long,
    val reimbursableCents: Long,
    val items: List<LedgerEntry>,
)

data class LedgerSummary(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val incomeCents: Long,
    val expenseCents: Long,
    val transferCents: Long = 0L,
    val entries: List<LedgerEntry>,
    val expenseBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val counterpartyBreakdown: List<CounterpartyBreakdownItem> = emptyList(),
    val runningBalanceAfterById: Map<String, Long> = emptyMap(),
) {
    val balanceCents: Long get() = incomeCents - expenseCents
}
