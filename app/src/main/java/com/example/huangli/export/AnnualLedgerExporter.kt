package com.example.huangli.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AnnualLedgerExportData(
    val year: Int,
    val bookLabel: String,
    val currency: LedgerCurrency,
    val entries: List<LedgerEntry>,
    val totalIncomeCents: Long,
    val totalExpenseCents: Long,
    val monthlySummaries: List<MonthlyLedgerBucket>,
)

data class MonthlyLedgerBucket(
    val month: Int,
    val entries: List<LedgerEntry>,
    val incomeCents: Long,
    val expenseCents: Long,
) {
    val netCents: Long get() = incomeCents - expenseCents
}

object AnnualLedgerExporter {

    private const val A4_PORTRAIT_W = 595
    private const val A4_PORTRAIT_H = 842

    fun buildYearData(
        year: Int,
        bookLabel: String,
        allEntries: List<LedgerEntry>,
        currency: LedgerCurrency,
    ): AnnualLedgerExportData {
        val yearEntries = allEntries
            .filter { it.date.year == year }
            .sortedWith(
                compareBy<LedgerEntry> { it.date }
                    .thenBy { it.timeText.ifBlank { "00:00" } }
                    .thenBy { it.createdAtEpochMillis },
            )
        val byMonth = yearEntries.groupBy { it.date.monthValue }
        val buckets = (1..12).map { m ->
            val list = byMonth[m].orEmpty()
            MonthlyLedgerBucket(
                month = m,
                entries = list,
                incomeCents = list.filter { it.type == LedgerEntryType.INCOME }.sumOf { it.amountCents },
                expenseCents = list.filter { it.type == LedgerEntryType.EXPENSE }.sumOf { it.amountCents },
            )
        }
        return AnnualLedgerExportData(
            year = year,
            bookLabel = bookLabel.ifBlank { "全部台账" },
            currency = currency,
            entries = yearEntries,
            totalIncomeCents = buckets.sumOf { it.incomeCents },
            totalExpenseCents = buckets.sumOf { it.expenseCents },
            monthlySummaries = buckets,
        )
    }

    suspend fun export(
        context: Context,
        year: Int,
        bookLabel: String,
        allEntries: List<LedgerEntry>,
        currency: LedgerCurrency,
        format: PrintableExportFormat,
    ): File = withContext(Dispatchers.IO) {
        val data = buildYearData(year, bookLabel, allEntries, currency)
        val safeBook = data.bookLabel.replace(Regex("""[^\p{L}\p{N}_-]"""), "_").ifBlank { "台账" }
        val file = File(
            ExportFileActions.exportDir(context),
            "每日黄历_${year}年度账单明细_${safeBook}.${format.extension}",
        )
        when (format) {
            PrintableExportFormat.PDF -> writePdf(data, file)
            PrintableExportFormat.DOCX -> writeDocx(data, file)
            PrintableExportFormat.XLSX -> writeXlsx(data, file)
        }
        file
    }

    // -------------------------------------------------------------------------
    // 1. PDF Generator (A4 Portrait, auto-paginated)
    // -------------------------------------------------------------------------
    private fun writePdf(data: AnnualLedgerExportData, target: File) {
        val document = PdfDocument()
        try {
            val crimson = Color.parseColor("#C62828")
            val green = Color.parseColor("#1B7A43")
            val darkText = Color.parseColor("#222222")
            val mutedText = Color.parseColor("#666666")
            val borderGray = Color.parseColor("#CCCCCC")
            val headerBg = Color.parseColor("#F7EFEA")
            val altRowBg = Color.parseColor("#FAFAFA")
            val subHeaderBg = Color.parseColor("#FDF2F2")

            val marginX = 32f
            val contentW = A4_PORTRAIT_W - marginX * 2
            val marginTop = 34f
            val footerY = A4_PORTRAIT_H - 22f
            val maxY = A4_PORTRAIT_H - 42f
            val sym = data.currency.symbol

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = crimson
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedText
                textSize = 9.5f
            }
            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 8.6f
            }
            val rightCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 8.6f
                textAlign = Paint.Align.RIGHT
            }
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderGray
                strokeWidth = 0.6f
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderGray
                style = Paint.Style.STROKE
                strokeWidth = 0.7f
            }

            var pageNum = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(A4_PORTRAIT_W, A4_PORTRAIT_H, pageNum).create())
            var canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            fun drawFooter(c: Canvas, pNum: Int) {
                val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = mutedText
                    textSize = 8f
                }
                c.drawLine(marginX, footerY - 12f, A4_PORTRAIT_W - marginX, footerY - 12f, linePaint)
                c.drawText("每日黄历 · ${data.year}年度账单明细（${data.bookLabel}）", marginX, footerY, fp)
                fp.textAlign = Paint.Align.RIGHT
                c.drawText("第 $pNum 页", A4_PORTRAIT_W - marginX, footerY, fp)
            }

            fun newPage(): Float {
                drawFooter(canvas, pageNum)
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(A4_PORTRAIT_W, A4_PORTRAIT_H, pageNum).create())
                canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                canvas.drawText("${data.year} 年度账单明细（续）", marginX, marginTop + 12f, sectionPaint)
                return marginTop + 26f
            }

            // --- Page 1 Header ---
            var y = marginTop + 18f
            canvas.drawText("${data.year} 年度账单明细", marginX, y, titlePaint)
            val metaRight = Paint(subPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(
                "台账：${data.bookLabel}  |  币种：${data.currency.code}  |  导出：${LocalDate.now()}",
                A4_PORTRAIT_W - marginX,
                y,
                metaRight,
            )
            y += 12f
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = crimson; strokeWidth = 1.4f }
            canvas.drawLine(marginX, y, A4_PORTRAIT_W - marginX, y, rulePaint)
            y += 14f

            // --- 4 KPI Cards ---
            val cardW = (contentW - 24f) / 4f
            val cardH = 44f
            val net = data.totalIncomeCents - data.totalExpenseCents
            val kpis = listOf(
                Triple("年度总收入", "+${ExportFileActions.formatMoneyYuan(data.totalIncomeCents, sym)}", green),
                Triple("年度总支出", "-${ExportFileActions.formatMoneyYuan(data.totalExpenseCents, sym)}", crimson),
                Triple("年度净结余", ExportFileActions.formatMoneyYuan(net, sym), darkText),
                Triple("记录总笔数", "${data.entries.size} 笔", darkText),
            )
            kpis.forEachIndexed { idx, (label, value, vColor) ->
                val left = marginX + idx * (cardW + 8f)
                val rect = RectF(left, y, left + cardW, y + cardH)
                fillPaint.color = headerBg
                canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                canvas.drawText(label, left + 8f, y + 15f, subPaint)
                val vp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = vColor
                    textSize = 12f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                canvas.drawText(ellipsize(value, vp, cardW - 14f), left + 8f, y + 34f, vp)
            }
            y += cardH + 18f

            // --- 12-Month Summary Table ---
            canvas.drawText("一、月度收支汇总", marginX, y, sectionPaint)
            y += 10f
            val mCols = floatArrayOf(0f, 70f, 130f, 260f, 390f, contentW)
            val mRowH = 19f
            fillPaint.color = headerBg
            canvas.drawRect(marginX, y, marginX + contentW, y + mRowH, fillPaint)
            canvas.drawRect(marginX, y, marginX + contentW, y + mRowH, strokePaint)
            canvas.drawText("月份", marginX + 8f, y + 13f, thPaint)
            canvas.drawText("笔数", marginX + mCols[1] + 8f, y + 13f, thPaint)
            canvas.drawText("收入", marginX + mCols[2] + 8f, y + 13f, thPaint)
            canvas.drawText("支出", marginX + mCols[3] + 8f, y + 13f, thPaint)
            canvas.drawText("净结余", marginX + mCols[4] + 8f, y + 13f, thPaint)
            y += mRowH

            data.monthlySummaries.forEachIndexed { idx, bucket ->
                if (idx % 2 == 1) {
                    fillPaint.color = altRowBg
                    canvas.drawRect(marginX, y, marginX + contentW, y + mRowH, fillPaint)
                }
                canvas.drawLine(marginX, y + mRowH, marginX + contentW, y + mRowH, linePaint)
                canvas.drawText("${bucket.month}月", marginX + 8f, y + 13f, cellPaint)
                canvas.drawText("${bucket.entries.size}", marginX + mCols[1] + 8f, y + 13f, cellPaint)
                val incP = Paint(cellPaint).apply { color = if (bucket.incomeCents > 0) green else mutedText }
                val expP = Paint(cellPaint).apply { color = if (bucket.expenseCents > 0) crimson else mutedText }
                canvas.drawText(ExportFileActions.formatMoneyYuan(bucket.incomeCents, sym), marginX + mCols[2] + 8f, y + 13f, incP)
                canvas.drawText(ExportFileActions.formatMoneyYuan(bucket.expenseCents, sym), marginX + mCols[3] + 8f, y + 13f, expP)
                canvas.drawText(ExportFileActions.formatMoneyYuan(bucket.netCents, sym), marginX + mCols[4] + 8f, y + 13f, cellPaint)
                y += mRowH
            }
            y += 20f

            // --- Itemized Ledger Table ---
            if (y > maxY - 70f) y = newPage()
            canvas.drawText("二、年度账单明细", marginX, y, sectionPaint)
            y += 10f

            // Columns: 日期(68) | 类型(38) | 分类(74) | 账本/账户(92) | 金额(78) | 备注(remaining)
            val dCols = floatArrayOf(0f, 68f, 106f, 180f, 272f, 350f, contentW)
            val dRowH = 19f

            fun drawDetailHeader() {
                fillPaint.color = headerBg
                canvas.drawRect(marginX, y, marginX + contentW, y + dRowH, fillPaint)
                canvas.drawRect(marginX, y, marginX + contentW, y + dRowH, strokePaint)
                canvas.drawText("日期", marginX + 4f, y + 13f, thPaint)
                canvas.drawText("类型", marginX + dCols[1] + 4f, y + 13f, thPaint)
                canvas.drawText("分类", marginX + dCols[2] + 4f, y + 13f, thPaint)
                canvas.drawText("账本 / 账户", marginX + dCols[3] + 4f, y + 13f, thPaint)
                val rTh = Paint(thPaint).apply { textAlign = Paint.Align.RIGHT }
                canvas.drawText("金额", marginX + dCols[5] - 6f, y + 13f, rTh)
                canvas.drawText("备注", marginX + dCols[5] + 6f, y + 13f, thPaint)
                y += dRowH
            }

            if (data.entries.isEmpty()) {
                canvas.drawText("该年度暂无账单明细记录。", marginX, y + 14f, subPaint)
            } else {
                drawDetailHeader()
                val nonEmptyMonths = data.monthlySummaries.filter { it.entries.isNotEmpty() }
                nonEmptyMonths.forEach { bucket ->
                    if (y > maxY - dRowH * 2) {
                        y = newPage()
                        drawDetailHeader()
                    }
                    // Month band
                    fillPaint.color = subHeaderBg
                    canvas.drawRect(marginX, y, marginX + contentW, y + dRowH, fillPaint)
                    canvas.drawLine(marginX, y + dRowH, marginX + contentW, y + dRowH, linePaint)
                    val mTitle = "${data.year}年${bucket.month}月（${bucket.entries.size}笔）"
                    val mStat = "收 +${ExportFileActions.formatMoneyYuan(bucket.incomeCents, sym)}  支 -${ExportFileActions.formatMoneyYuan(bucket.expenseCents, sym)}  结余 ${ExportFileActions.formatMoneyYuan(bucket.netCents, sym)}"
                    val bTitleP = Paint(thPaint).apply { color = crimson }
                    canvas.drawText(mTitle, marginX + 6f, y + 13f, bTitleP)
                    val bStatP = Paint(rightCellPaint).apply { color = darkText }
                    canvas.drawText(mStat, marginX + contentW - 6f, y + 13f, bStatP)
                    y += dRowH

                    bucket.entries.forEachIndexed { idx, entry ->
                        if (y > maxY - dRowH) {
                            y = newPage()
                            drawDetailHeader()
                        }
                        if (idx % 2 == 1) {
                            fillPaint.color = altRowBg
                            canvas.drawRect(marginX, y, marginX + contentW, y + dRowH, fillPaint)
                        }
                        canvas.drawLine(marginX, y + dRowH, marginX + contentW, y + dRowH, linePaint)

                        canvas.drawText(entry.date.toString(), marginX + 4f, y + 13f, cellPaint)
                        val typeColor = when (entry.type) {
                            LedgerEntryType.INCOME -> green
                            LedgerEntryType.EXPENSE -> crimson
                            LedgerEntryType.TRANSFER -> mutedText
                        }
                        val tPaint = Paint(cellPaint).apply { color = typeColor }
                        canvas.drawText(entry.type.displayName, marginX + dCols[1] + 4f, y + 13f, tPaint)
                        canvas.drawText(ellipsize(entry.category, cellPaint, dCols[3] - dCols[2] - 8f), marginX + dCols[2] + 4f, y + 13f, cellPaint)

                        val bookAcc = listOf(entry.bookName, entry.account).filter { it.isNotBlank() }.joinToString("·")
                        canvas.drawText(ellipsize(bookAcc, cellPaint, dCols[4] - dCols[3] - 8f), marginX + dCols[3] + 4f, y + 13f, cellPaint)

                        val signed = when (entry.type) {
                            LedgerEntryType.INCOME -> "+${ExportFileActions.formatMoneyYuan(entry.amountCents, sym)}"
                            LedgerEntryType.EXPENSE -> "-${ExportFileActions.formatMoneyYuan(entry.amountCents, sym)}"
                            LedgerEntryType.TRANSFER -> ExportFileActions.formatMoneyYuan(entry.amountCents, sym)
                        }
                        val amtPaint = Paint(rightCellPaint).apply {
                            color = typeColor
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        }
                        canvas.drawText(ellipsize(signed, amtPaint, dCols[5] - dCols[4] - 8f), marginX + dCols[5] - 6f, y + 13f, amtPaint)

                        val memo = listOf(entry.counterparty, entry.note).filter { it.isNotBlank() }.joinToString(" · ")
                        canvas.drawText(ellipsize(memo, cellPaint, contentW - dCols[5] - 10f), marginX + dCols[5] + 6f, y + 13f, cellPaint)
                        y += dRowH
                    }
                }
            }

            drawFooter(canvas, pageNum)
            document.finishPage(page)
            FileOutputStream(target).use { out -> document.writeTo(out) }
        } finally {
            document.close()
        }
    }

    // -------------------------------------------------------------------------
    // 2. Word (.docx) Generator — A4 Portrait
    // -------------------------------------------------------------------------
    private fun writeDocx(data: AnnualLedgerExportData, target: File) {
        val esc = OfficeXmlHelper::escapeXml
        val sym = data.currency.symbol
        val net = data.totalIncomeCents - data.totalExpenseCents

        val body = StringBuilder()
        body.append(
            """
            <w:p><w:pPr><w:spacing w:after="80"/></w:pPr>
              <w:r><w:rPr><w:b/><w:color w:val="C62828"/><w:sz w:val="36"/></w:rPr><w:t>${data.year} 年度账单明细</w:t></w:r>
            </w:p>
            <w:p><w:pPr><w:spacing w:after="160"/></w:pPr>
              <w:r><w:rPr><w:color w:val="666666"/><w:sz w:val="18"/></w:rPr><w:t>台账：${esc(data.bookLabel)}  |  币种：${esc(data.currency.code)}  |  总收入：+${esc(ExportFileActions.formatMoneyYuan(data.totalIncomeCents, sym))}  |  总支出：-${esc(ExportFileActions.formatMoneyYuan(data.totalExpenseCents, sym))}  |  结余：${esc(ExportFileActions.formatMoneyYuan(net, sym))}（共 ${data.entries.size} 笔）</w:t></w:r>
            </w:p>
            """.trimIndent(),
        )

        // Monthly Summary Table
        body.append("""<w:p><w:r><w:rPr><w:b/><w:sz w:val="24"/></w:rPr><w:t>一、月度收支汇总</w:t></w:r></w:p>""")
        body.append(docxTableStart())
        body.append(docxHeaderRow(listOf("月份" to 1600, "笔数" to 1400, "收入" to 2600, "支出" to 2600, "净结余" to 2600)))
        data.monthlySummaries.forEach { b ->
            body.append(
                docxDataRow(
                    listOf(
                        "${b.month}月" to 1600,
                        "${b.entries.size}" to 1400,
                        ExportFileActions.formatMoneyYuan(b.incomeCents, sym) to 2600,
                        ExportFileActions.formatMoneyYuan(b.expenseCents, sym) to 2600,
                        ExportFileActions.formatMoneyYuan(b.netCents, sym) to 2600,
                    ),
                ),
            )
        }
        body.append("</w:tbl>")

        // Itemized Table
        body.append("""<w:p><w:pPr><w:spacing w:before="220" w:after="80"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="24"/></w:rPr><w:t>二、年度账单明细</w:t></w:r></w:p>""")
        body.append(docxTableStart())
        body.append(docxHeaderRow(listOf("日期" to 1500, "类型" to 900, "分类" to 1500, "账本/账户" to 2000, "金额" to 1700, "备注" to 3200)))
        if (data.entries.isEmpty()) {
            body.append(docxDataRow(listOf("该年度暂无记录" to 1500, "" to 900, "" to 1500, "" to 2000, "" to 1700, "" to 3200)))
        } else {
            data.entries.forEach { e ->
                val signed = when (e.type) {
                    LedgerEntryType.INCOME -> "+${ExportFileActions.formatMoneyYuan(e.amountCents, sym)}"
                    LedgerEntryType.EXPENSE -> "-${ExportFileActions.formatMoneyYuan(e.amountCents, sym)}"
                    LedgerEntryType.TRANSFER -> ExportFileActions.formatMoneyYuan(e.amountCents, sym)
                }
                val bookAcc = listOf(e.bookName, e.account).filter { it.isNotBlank() }.joinToString("·")
                val memo = listOf(e.counterparty, e.note).filter { it.isNotBlank() }.joinToString(" · ")
                body.append(
                    docxDataRow(
                        listOf(
                            e.date.toString() to 1500,
                            e.type.displayName to 900,
                            e.category to 1500,
                            bookAcc to 2000,
                            signed to 1700,
                            memo to 3200,
                        ),
                    ),
                )
            }
        }
        body.append("</w:tbl>")

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    $body
    <w:sectPr>
      <w:pgSz w:w="11906" w:h="16838"/>
      <w:pgMar w:top="720" w:right="540" w:bottom="720" w:left="540" w:header="360" w:footer="360" w:gutter="0"/>
    </w:sectPr>
  </w:body>
</w:document>"""

        val entries = linkedMapOf(
            "[Content_Types].xml" to DOCX_CONTENT_TYPES,
            "_rels/.rels" to DOCX_ROOT_RELS,
            "word/_rels/document.xml.rels" to DOCX_DOC_RELS,
            "word/styles.xml" to DOCX_STYLES,
            "word/document.xml" to documentXml,
        )
        OfficeXmlHelper.writeZip(target, entries)
    }

    // -------------------------------------------------------------------------
    // 3. Excel (.xlsx) Generator — 2 sheets (年度汇总 + 账单明细), A4 Portrait
    // -------------------------------------------------------------------------
    private fun writeXlsx(data: AnnualLedgerExportData, target: File) {
        val summarySheet = buildXlsxSummarySheet(data)
        val detailSheet = buildXlsxDetailSheet(data)

        val entries = linkedMapOf(
            "[Content_Types].xml" to XLSX_CONTENT_TYPES,
            "_rels/.rels" to XLSX_ROOT_RELS,
            "xl/_rels/workbook.xml.rels" to XLSX_WORKBOOK_RELS,
            "xl/workbook.xml" to XLSX_WORKBOOK,
            "xl/styles.xml" to XLSX_STYLES,
            "xl/worksheets/sheet1.xml" to summarySheet,
            "xl/worksheets/sheet2.xml" to detailSheet,
        )
        OfficeXmlHelper.writeZip(target, entries)
    }

    private fun buildXlsxSummarySheet(data: AnnualLedgerExportData): String {
        val esc = OfficeXmlHelper::escapeXml
        val sym = data.currency.symbol
        val net = data.totalIncomeCents - data.totalExpenseCents
        val rows = StringBuilder()
        rows.append("""    <row r="1" ht="28" customHeight="1"><c r="A1" t="inlineStr" s="1"><is><t>${data.year} 年度账单汇总（${esc(data.bookLabel)} · ${esc(data.currency.code)}）</t></is></c></row>""" + "\n")
        rows.append(
            """    <row r="2" ht="22" customHeight="1">
      <c r="A2" t="inlineStr" s="2"><is><t>年度总收入</t></is></c>
      <c r="B2" t="inlineStr" s="3"><is><t>+${esc(ExportFileActions.formatMoneyYuan(data.totalIncomeCents, sym))}</t></is></c>
      <c r="C2" t="inlineStr" s="2"><is><t>年度总支出</t></is></c>
      <c r="D2" t="inlineStr" s="3"><is><t>-${esc(ExportFileActions.formatMoneyYuan(data.totalExpenseCents, sym))}</t></is></c>
      <c r="E2" t="inlineStr" s="2"><is><t>年度结余：${esc(ExportFileActions.formatMoneyYuan(net, sym))}（${data.entries.size}笔）</t></is></c>
    </row>
""",
        )
        rows.append(
            """    <row r="4" ht="22" customHeight="1">
      <c r="A4" t="inlineStr" s="2"><is><t>月份</t></is></c>
      <c r="B4" t="inlineStr" s="2"><is><t>笔数</t></is></c>
      <c r="C4" t="inlineStr" s="2"><is><t>月收入 (${esc(data.currency.code)})</t></is></c>
      <c r="D4" t="inlineStr" s="2"><is><t>月支出 (${esc(data.currency.code)})</t></is></c>
      <c r="E4" t="inlineStr" s="2"><is><t>月净结余 (${esc(data.currency.code)})</t></is></c>
    </row>
""",
        )
        data.monthlySummaries.forEachIndexed { idx, b ->
            val r = idx + 5
            rows.append(
                """    <row r="$r" ht="20" customHeight="1">
      <c r="A$r" t="inlineStr" s="3"><is><t>${b.month}月</t></is></c>
      <c r="B$r" s="3"><v>${b.entries.size}</v></c>
      <c r="C$r" s="3"><v>${ExportFileActions.formatPlainYuan(b.incomeCents)}</v></c>
      <c r="D$r" s="3"><v>${ExportFileActions.formatPlainYuan(b.expenseCents)}</v></c>
      <c r="E$r" s="3"><v>${ExportFileActions.formatPlainYuan(b.netCents)}</v></c>
    </row>
""",
            )
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetPr><pageSetUpPr fitToPage="1"/></sheetPr>
  <cols>
    <col min="1" max="1" width="12" customWidth="1"/>
    <col min="2" max="2" width="12" customWidth="1"/>
    <col min="3" max="5" width="18" customWidth="1"/>
  </cols>
  <sheetData>
$rows  </sheetData>
  <mergeCells count="1"><mergeCell ref="A1:E1"/></mergeCells>
  <pageMargins left="0.4" right="0.4" top="0.5" bottom="0.5" header="0.2" footer="0.2"/>
  <pageSetup paperSize="9" orientation="portrait" fitToWidth="1" fitToHeight="0"/>
</worksheet>"""
    }

    private fun buildXlsxDetailSheet(data: AnnualLedgerExportData): String {
        val esc = OfficeXmlHelper::escapeXml
        val rows = StringBuilder()
        val headers = listOf("日期", "时间", "所属台账", "类型", "分类", "金额(${data.currency.code})", "资金账户", "结清状态", "往来对象", "备注")
        rows.append("""    <row r="1" ht="24" customHeight="1">""" + "\n")
        headers.forEachIndexed { col, title ->
            rows.append("""      <c r="${OfficeXmlHelper.colRef(col, 1)}" t="inlineStr" s="2"><is><t>${esc(title)}</t></is></c>""" + "\n")
        }
        rows.append("    </row>\n")

        data.entries.forEachIndexed { idx, e ->
            val r = idx + 2
            val signed = when (e.type) {
                LedgerEntryType.INCOME -> ExportFileActions.formatPlainYuan(e.amountCents)
                LedgerEntryType.EXPENSE -> "-${ExportFileActions.formatPlainYuan(e.amountCents)}"
                LedgerEntryType.TRANSFER -> ExportFileActions.formatPlainYuan(e.amountCents)
            }
            val vals = listOf(
                e.date.toString(),
                e.timeText,
                e.bookName,
                e.type.displayName,
                e.category,
                signed,
                e.account,
                e.settleStatus.displayName,
                e.counterparty,
                e.note,
            )
            rows.append("""    <row r="$r" ht="20" customHeight="1">""" + "\n")
            vals.forEachIndexed { col, v ->
                if (col == 5) {
                    rows.append("""      <c r="${OfficeXmlHelper.colRef(col, r)}" s="3"><v>$v</v></c>""" + "\n")
                } else {
                    rows.append("""      <c r="${OfficeXmlHelper.colRef(col, r)}" t="inlineStr" s="3"><is><t>${esc(v)}</t></is></c>""" + "\n")
                }
            }
            rows.append("    </row>\n")
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetPr><pageSetUpPr fitToPage="1"/></sheetPr>
  <cols>
    <col min="1" max="1" width="13" customWidth="1"/>
    <col min="2" max="2" width="9" customWidth="1"/>
    <col min="3" max="5" width="13" customWidth="1"/>
    <col min="6" max="6" width="14" customWidth="1"/>
    <col min="7" max="9" width="13" customWidth="1"/>
    <col min="10" max="10" width="28" customWidth="1"/>
  </cols>
  <sheetData>
$rows  </sheetData>
  <pageMargins left="0.3" right="0.3" top="0.4" bottom="0.4" header="0.2" footer="0.2"/>
  <pageSetup paperSize="9" orientation="portrait" fitToWidth="1" fitToHeight="0"/>
</worksheet>"""
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) end--
        return text.substring(0, end) + "…"
    }

    private fun docxTableStart(): String = """
        <w:tbl>
          <w:tblPr>
            <w:tblW w:w="10800" w:type="dxa"/>
            <w:tblBorders>
              <w:top w:val="single" w:sz="6" w:color="999999"/>
              <w:left w:val="single" w:sz="6" w:color="999999"/>
              <w:bottom w:val="single" w:sz="6" w:color="999999"/>
              <w:right w:val="single" w:sz="6" w:color="999999"/>
              <w:insideH w:val="single" w:sz="4" w:color="CCCCCC"/>
              <w:insideV w:val="single" w:sz="4" w:color="CCCCCC"/>
            </w:tblBorders>
          </w:tblPr>
    """.trimIndent()

    private fun docxHeaderRow(cols: List<Pair<String, Int>>): String = buildString {
        append("<w:tr>")
        cols.forEach { (title, w) ->
            append(
                """<w:tc><w:tcPr><w:tcW w:w="$w" w:type="dxa"/><w:shd w:val="clear" w:fill="F7EFEA"/></w:tcPr>
                  <w:p><w:pPr><w:spacing w:before="40" w:after="40"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="18"/></w:rPr><w:t>${OfficeXmlHelper.escapeXml(title)}</w:t></w:r></w:p></w:tc>""",
            )
        }
        append("</w:tr>")
    }

    private fun docxDataRow(cols: List<Pair<String, Int>>): String = buildString {
        append("<w:tr>")
        cols.forEach { (value, w) ->
            append(
                """<w:tc><w:tcPr><w:tcW w:w="$w" w:type="dxa"/></w:tcPr>
                  <w:p><w:pPr><w:spacing w:before="30" w:after="30"/></w:pPr><w:r><w:rPr><w:sz w:val="17"/></w:rPr><w:t>${OfficeXmlHelper.escapeXml(value)}</w:t></w:r></w:p></w:tc>""",
            )
        }
        append("</w:tr>")
    }

    private const val DOCX_CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>"""

    private const val DOCX_ROOT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

    private const val DOCX_DOC_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val DOCX_STYLES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii="Calibri" w:hAnsi="Calibri" w:eastAsia="Microsoft YaHei"/><w:sz w:val="18"/></w:rPr></w:rPrDefault></w:docDefaults>
</w:styles>"""

    private const val XLSX_CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private const val XLSX_ROOT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val XLSX_WORKBOOK_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
</Relationships>"""

    private const val XLSX_WORKBOOK = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="年度汇总" sheetId="1" r:id="rId1"/>
    <sheet name="账单明细" sheetId="2" r:id="rId2"/>
  </sheets>
</workbook>"""

    private const val XLSX_STYLES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="3">
    <font><sz val="10"/><color rgb="FF222222"/><name val="Microsoft YaHei"/></font>
    <font><b/><sz val="14"/><color rgb="FFC62828"/><name val="Microsoft YaHei"/></font>
    <font><b/><sz val="10"/><color rgb="FF222222"/><name val="Microsoft YaHei"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFF7EFEA"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFCCCCCC"/></left>
      <right style="thin"><color rgb="FFCCCCCC"/></right>
      <top style="thin"><color rgb="FFCCCCCC"/></top>
      <bottom style="thin"><color rgb="FFCCCCCC"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="4">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1" applyAlignment="1"><alignment vertical="center"/></xf>
    <xf numFmtId="0" fontId="2" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf>
  </cellXfs>
</styleSheet>"""
}
