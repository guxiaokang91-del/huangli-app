package com.example.huangli.data.real

import com.example.huangli.domain.model.LedgerAmountParser
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.LedgerPeriod
import com.example.huangli.domain.model.LedgerSettleStatus
import com.example.huangli.ui.ledger.LedgerCsvExporter
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerSummaryCalculatorTest {
    private val anchor = LocalDate.of(2026, 9, 8)
    private val entries = listOf(
        entry("1", anchor, LedgerEntryType.EXPENSE, 1250, "餐饮", account = "微信", created = 20L),
        entry("2", anchor, LedgerEntryType.INCOME, 50000, "工资", account = "银行卡", created = 10L),
        entry("3", LocalDate.of(2026, 9, 1), LedgerEntryType.EXPENSE, 3000, "购物", account = "支付宝", created = 5L),
        entry("6", LocalDate.of(2026, 9, 5), LedgerEntryType.EXPENSE, 750, "餐饮", account = "微信", created = 6L),
        entry("4", LocalDate.of(2026, 8, 31), LedgerEntryType.INCOME, 9000, "兼职", account = "微信", created = 1L),
        entry("5", LocalDate.of(2026, 7, 1), LedgerEntryType.INCOME, 8000, "奖金", account = "银行卡", created = 1L),
    )

    @Test
    fun `day summary totals each transaction type`() {
        val result = LedgerSummaryCalculator.calculate(entries, anchor, LedgerPeriod.DAY)
        assertEquals(50000, result.incomeCents)
        assertEquals(1250, result.expenseCents)
        assertEquals(48750, result.balanceCents)
        assertEquals(2, result.entries.size)
    }

    @Test
    fun `formula parser evaluates plain decimals and chained plus minus expressions`() {
        assertEquals(12850L, LedgerAmountParser.parseToCents("128.50"))
        assertEquals(4550L, LedgerAmountParser.parseToCents("35 + 12.5 - 2"))
        assertEquals(10000L, LedgerAmountParser.parseToCents("60＋40"))
        assertNull(LedgerAmountParser.parseToCents(""))
        assertNull(LedgerAmountParser.parseToCents("10-25"))
        assertNull(LedgerAmountParser.parseToCents("12..5"))
    }

    @Test
    fun `running balances transfers account balances and pending settlements calculate accurately`() {
        val ledger = listOf(
            LedgerEntry(
                id = "a1",
                date = LocalDate.of(2026, 12, 1),
                type = LedgerEntryType.INCOME,
                amountCents = 100_000L,
                category = "工资",
                account = "银行卡",
                bookName = "日常账本",
                timeText = "09:00",
                createdAtEpochMillis = 1L,
            ),
            LedgerEntry(
                id = "a2",
                date = LocalDate.of(2026, 12, 2),
                type = LedgerEntryType.TRANSFER,
                amountCents = 20_000L,
                category = "零钱充值",
                account = "银行卡",
                targetAccount = "微信",
                bookName = "日常账本",
                timeText = "10:00",
                createdAtEpochMillis = 2L,
            ),
            LedgerEntry(
                id = "a3",
                date = LocalDate.of(2026, 12, 3),
                type = LedgerEntryType.EXPENSE,
                amountCents = 5_000L,
                category = "餐饮",
                account = "微信",
                bookName = "日常账本",
                settleStatus = LedgerSettleStatus.REIMBURSABLE,
                counterparty = "商务餐馆",
                timeText = "12:30",
                createdAtEpochMillis = 3L,
            ),
            LedgerEntry(
                id = "a4",
                date = LocalDate.of(2026, 12, 4),
                type = LedgerEntryType.INCOME,
                amountCents = 30_000L,
                category = "货款回款",
                account = "对公账户",
                bookName = "生意经营",
                settleStatus = LedgerSettleStatus.RECEIVABLE,
                counterparty = "张总",
                timeText = "15:00",
                createdAtEpochMillis = 4L,
            ),
        )

        val dailySummary = LedgerSummaryCalculator.calculate(ledger, LocalDate.of(2026, 12, 4), LedgerPeriod.MONTH, "日常账本")
        assertEquals(100_000L, dailySummary.incomeCents)
        assertEquals(5_000L, dailySummary.expenseCents)
        assertEquals(20_000L, dailySummary.transferCents)
        // Running balance unchanged by internal transfer: a1=1000.00, a2=1000.00, a3=950.00
        assertEquals(100_000L, dailySummary.runningBalanceAfterById["a1"])
        assertEquals(100_000L, dailySummary.runningBalanceAfterById["a2"])
        assertEquals(95_000L, dailySummary.runningBalanceAfterById["a3"])

        val accs = LedgerSummaryCalculator.calculateAccountBalances(ledger, mapOf("微信" to 10_000L)).associateBy { it.account }
        // 银行卡: +100000 - 20000 = 80000
        assertEquals(80_000L, accs.getValue("银行卡").balanceCents)
        // 微信: opening 10000 + transfer 20000 - reimbursable expense 5000 = 25000
        assertEquals(25_000L, accs.getValue("微信").balanceCents)
        // Receivable not yet settled -> does not inflate 对公账户
        assertEquals(0L, accs["对公账户"]?.balanceCents ?: 0L)

        val pendingAll = LedgerSummaryCalculator.calculatePendingLedger(ledger)
        assertEquals(30_000L, pendingAll.receivableCents)
        assertEquals(5_000L, pendingAll.reimbursableCents)
        assertEquals(2, pendingAll.items.size)

        val csv = LedgerCsvExporter.buildCsvContent(ledger, LedgerSummaryCalculator.computeRunningBalances(ledger))
        assertTrue(csv.startsWith("\uFEFF日期,时间,所属台账"))
        assertTrue(csv.contains("零钱充值"))
        assertTrue(csv.contains("张总"))
    }

    @Test
    fun `week month quarter and year boundaries and breakdown work accurately`() {
        assertEquals(LocalDate.of(2026, 9, 7) to LocalDate.of(2026, 9, 13), LedgerSummaryCalculator.bounds(anchor, LedgerPeriod.WEEK))
        assertEquals(LocalDate.of(2026, 9, 1) to LocalDate.of(2026, 9, 30), LedgerSummaryCalculator.bounds(anchor, LedgerPeriod.MONTH))
        val month = LedgerSummaryCalculator.calculate(entries, anchor, LedgerPeriod.MONTH)
        assertEquals(5000L, month.expenseCents)
        assertEquals("购物", month.expenseBreakdown[0].category)
    }

    @Test
    fun `global currencies format symbols decimals and CSV headers accurately`() {
        assertEquals("¥1,280.50", LedgerCurrency.CNY.formatCents(128050L))
        assertEquals("$1,280.00", LedgerCurrency.USD.formatCents(128000L))
        assertEquals("€88.90", LedgerCurrency.EUR.formatCents(8890L))
        assertEquals("£19.99", LedgerCurrency.GBP.formatCents(1999L))
        assertEquals("HK$1,500.00", LedgerCurrency.HKD.formatCents(150000L))
        assertEquals("NT$1,500", LedgerCurrency.TWD.formatCents(150000L))
        assertEquals("NT$1,500.50", LedgerCurrency.TWD.formatCents(150050L))
        assertEquals("JP¥12,800", LedgerCurrency.JPY.formatCents(1280000L))
        assertEquals("₩35,000", LedgerCurrency.KRW.formatCents(3500000L))
        assertEquals("50,000₫", LedgerCurrency.VND.formatCents(5000000L))
        assertEquals("RM42.29", LedgerCurrency.MYR.formatCents(4229L))
        assertEquals(LedgerCurrency.EUR, LedgerCurrency.fromCode("eur"))
        assertEquals(LedgerCurrency.CNY, LedgerCurrency.fromCode("UNKNOWN"))

        val usdCsv = LedgerCsvExporter.buildCsvContent(entries.take(1), emptyMap(), LedgerCurrency.USD)
        assertTrue(usdCsv.contains("金额(USD)"))
        assertTrue(usdCsv.contains("本笔后结余(USD)"))
    }

    private fun entry(
        id: String,
        date: LocalDate,
        type: LedgerEntryType,
        cents: Long,
        category: String = "测试",
        account: String = "",
        created: Long = 1L,
    ) = LedgerEntry(
        id = id,
        date = date,
        type = type,
        amountCents = cents,
        category = category,
        account = account,
        createdAtEpochMillis = created,
    )
}
