package com.example.huangli.export

import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class AnnualExportTest {

    @Test
    fun annualLedgerBuildYearDataFiltersAndAggregatesTwelveMonths() {
        val entries = listOf(
            LedgerEntry(
                id = "1",
                date = LocalDate.of(2027, 1, 4),
                type = LedgerEntryType.INCOME,
                amountCents = 500_00L,
                category = "工资",
                note = "一月入账",
            ),
            LedgerEntry(
                id = "2",
                date = LocalDate.of(2027, 1, 15),
                type = LedgerEntryType.EXPENSE,
                amountCents = 120_50L,
                category = "餐饮",
                note = "聚餐",
            ),
            LedgerEntry(
                id = "3",
                date = LocalDate.of(2026, 12, 31),
                type = LedgerEntryType.EXPENSE,
                amountCents = 999_00L,
                category = "跨年忽略",
            ),
        )

        val result = AnnualLedgerExporter.buildYearData(
            year = 2027,
            bookLabel = "全部台账",
            allEntries = entries,
            currency = LedgerCurrency.CNY,
        )

        assertEquals(2027, result.year)
        assertEquals(2, result.entries.size)
        assertEquals(12, result.monthlySummaries.size)
        assertEquals(500_00L, result.totalIncomeCents)
        assertEquals(120_50L, result.totalExpenseCents)
        assertEquals(379_50L, result.monthlySummaries[0].netCents)
        assertEquals(0, result.monthlySummaries[1].entries.size)
    }

    @Test
    fun officeXmlHelperEscapesAndFormatsCellRefs() {
        assertEquals("A&amp;B &lt;C&gt; &quot;D&quot;", OfficeXmlHelper.escapeXml("A&B <C> \"D\""))
        assertEquals("A1", OfficeXmlHelper.colRef(0, 1))
        assertEquals("H12", OfficeXmlHelper.colRef(7, 12))
        assertEquals("AA3", OfficeXmlHelper.colRef(26, 3))
    }
}
