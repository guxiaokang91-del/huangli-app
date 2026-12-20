package com.example.huangli.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.HolidayBadgeKind
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.RegionalHolidayEngine
import com.example.huangli.domain.repository.AlmanacRepository
import com.example.huangli.ui.i18n.ResolvedLanguage
import java.io.File
import java.io.FileOutputStream
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MonthlyCalendarSheetData(
    val year: Int,
    val month: Int,
    val lunarYearLabel: String,
    val zodiac: String,
    val days: List<AlmanacDaySummary>,
    val notesByDay: Map<Int, List<CalendarNote>>,
    val monthIncomeCents: Long,
    val monthExpenseCents: Long,
    val monthEntryCount: Int,
    val currency: LedgerCurrency,
    val includeLedgerSummary: Boolean,
    val language: ResolvedLanguage,
)

object AnnualCalendarExporter {

    private const val A4_LANDSCAPE_W = 842
    private const val A4_LANDSCAPE_H = 595

    private val CHINESE_MONTHS = listOf(
        "壹月", "贰月", "叁月", "肆月", "伍月", "陆月",
        "柒月", "捌月", "玖月", "拾月", "拾壹月", "拾贰月",
    )

    private val ENGLISH_MONTHS = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    private val WEEKDAY_HEADERS = listOf("星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六")

    suspend fun buildYearData(
        year: Int,
        almanacRepository: AlmanacRepository,
        notes: List<CalendarNote>,
        ledgerEntries: List<LedgerEntry>,
        currency: LedgerCurrency,
        includeLedgerSummary: Boolean,
        language: ResolvedLanguage,
    ): List<MonthlyCalendarSheetData> = withContext(Dispatchers.Default) {
        val midYearDay = almanacRepository.getDay(LocalDate.of(year, 6, 15))
        val lunarYearLabel = "农历${midYearDay.ganzhi.year}年"
        val zodiac = midYearDay.zodiac.ifBlank { "吉" }

        val notesByMonth = notes.filter { it.date.year == year }.groupBy { it.date.monthValue }
        val entriesByMonth = ledgerEntries.filter { it.date.year == year }.groupBy { it.date.monthValue }

        (1..12).map { month ->
            val days = almanacRepository.getMonth(YearMonth.of(year, month))
            val monthNotes = notesByMonth[month].orEmpty()
                .sortedWith(compareBy<CalendarNote> { it.date.dayOfMonth }.thenBy { it.createdAtEpochMillis })
                .groupBy { it.date.dayOfMonth }
            val monthEntries = entriesByMonth[month].orEmpty()
            val income = monthEntries.filter { it.type == LedgerEntryType.INCOME }.sumOf { it.amountCents }
            val expense = monthEntries.filter { it.type == LedgerEntryType.EXPENSE }.sumOf { it.amountCents }
            MonthlyCalendarSheetData(
                year = year,
                month = month,
                lunarYearLabel = lunarYearLabel,
                zodiac = zodiac,
                days = days,
                notesByDay = monthNotes,
                monthIncomeCents = income,
                monthExpenseCents = expense,
                monthEntryCount = monthEntries.size,
                currency = currency,
                includeLedgerSummary = includeLedgerSummary,
                language = language,
            )
        }
    }

    suspend fun export(
        context: Context,
        year: Int,
        format: PrintableExportFormat,
        almanacRepository: AlmanacRepository,
        notes: List<CalendarNote>,
        ledgerEntries: List<LedgerEntry>,
        currency: LedgerCurrency,
        includeLedgerSummary: Boolean,
        language: ResolvedLanguage,
    ): File = withContext(Dispatchers.IO) {
        val sheets = buildYearData(
            year = year,
            almanacRepository = almanacRepository,
            notes = notes,
            ledgerEntries = ledgerEntries,
            currency = currency,
            includeLedgerSummary = includeLedgerSummary,
            language = language,
        )
        val suffix = if (includeLedgerSummary) "_含月总账" else ""
        val file = File(
            ExportFileActions.exportDir(context),
            "每日黄历_${year}年度月历${suffix}.${format.extension}",
        )
        when (format) {
            PrintableExportFormat.PDF -> writePdf(sheets, file)
            PrintableExportFormat.DOCX -> writeDocx(sheets, file)
            PrintableExportFormat.XLSX -> writeXlsx(sheets, file)
        }
        file
    }

    // -------------------------------------------------------------------------
    // 1. PDF Generator (A4 Landscape, 12 pages = 1 page per month)
    // -------------------------------------------------------------------------
    private fun writePdf(sheets: List<MonthlyCalendarSheetData>, target: File) {
        val document = PdfDocument()
        try {
            sheets.forEachIndexed { idx, sheet ->
                val pageInfo = PdfDocument.PageInfo.Builder(A4_LANDSCAPE_W, A4_LANDSCAPE_H, idx + 1).create()
                val page = document.startPage(pageInfo)
                drawMonthPage(page.canvas, sheet)
                document.finishPage(page)
            }
            FileOutputStream(target).use { out -> document.writeTo(out) }
        } finally {
            document.close()
        }
    }

    private fun drawMonthPage(canvas: Canvas, sheet: MonthlyCalendarSheetData) {
        val crimson = Color.parseColor("#D62044")
        val darkText = Color.parseColor("#222222")
        val mutedText = Color.parseColor("#666666")
        val lightLine = Color.parseColor("#D8D8D8")
        val noteRuleLine = Color.parseColor("#ECECEC")
        val noteHighlightBg = Color.parseColor("#FFF0F5")
        val watermarkColor = Color.parseColor("#F1F1F1")
        val ledgerBoxBg = Color.parseColor("#FFF8F2")
        val ledgerBoxBorder = Color.parseColor("#E6C6A8")
        val greenIncome = Color.parseColor("#1B7A43")

        val marginX = 28f
        val marginTop = 22f
        val marginBottom = 22f

        canvas.drawColor(Color.WHITE)

        // --- Header ---
        val yearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val yearText = sheet.year.toString()
        val headerBaseline = marginTop + 42f
        canvas.drawText(yearText, marginX, headerBaseline, yearPaint)
        val yearWidth = yearPaint.measureText(yearText)

        // Lunar year + Zodiac badges ("农历丁未年" + "羊 年 行 大 运")
        val subX = marginX + yearWidth + 14f
        val lunarYearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(sheet.lunarYearLabel, subX, marginTop + 21f, lunarYearPaint)

        val badgeChars = listOf(sheet.zodiac.take(1), "年", "行", "大", "运")
        val badgeRadius = 7.5f
        val badgeCenterY = marginTop + 37f
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            style = Paint.Style.FILL
        }
        val badgeCharPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        badgeChars.forEachIndexed { i, ch ->
            val cx = subX + badgeRadius + i * (badgeRadius * 2f + 3f)
            canvas.drawCircle(cx, badgeCenterY, badgeRadius, badgeBgPaint)
            canvas.drawText(ch, cx, badgeCenterY + 3.5f, badgeCharPaint)
        }

        // Right Month Title ("壹月 January")
        val cnMonth = CHINESE_MONTHS[sheet.month - 1]
        val enMonth = ENGLISH_MONTHS[sheet.month - 1]
        val enMonthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val cnMonthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val enWidth = enMonthPaint.measureText(enMonth)
        val cnWidth = cnMonthPaint.measureText(cnMonth)
        val rightEdge = A4_LANDSCAPE_W - marginX
        val enX = rightEdge - enWidth
        val cnX = enX - 8f - cnWidth
        canvas.drawText(cnMonth, cnX, headerBaseline - 2f, cnMonthPaint)
        canvas.drawText(enMonth, enX, headerBaseline - 2f, enMonthPaint)

        // Middle horizontal crimson line between badges and month title
        val ruleStartX = subX + badgeChars.size * (badgeRadius * 2f + 3f) + 26f
        val ruleEndX = cnX - 24f
        if (ruleEndX > ruleStartX + 20f) {
            val headerRulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = crimson
                strokeWidth = 0.9f
            }
            canvas.drawLine(ruleStartX, badgeCenterY, ruleEndX, badgeCenterY, headerRulePaint)
        }

        // --- Body Layout: Left Calendar Grid + Right Notes Card ---
        val bodyTop = marginTop + 66f
        val bodyBottom = A4_LANDSCAPE_H - marginBottom
        val gap = 16f
        val rightCardW = 196f
        val gridLeft = marginX
        val gridRight = rightEdge - rightCardW - gap
        val gridW = gridRight - gridLeft
        val rightCardLeft = gridRight + gap
        val rightCardRight = rightEdge

        // Determine rows needed (5 or 6 weeks, Sunday-first)
        val firstDay = LocalDate.of(sheet.year, sheet.month, 1)
        val firstCol = sundayFirstIndex(firstDay.dayOfWeek)
        val totalSlots = firstCol + sheet.days.size
        val weekRows = if (totalSlots > 35) 6 else 5

        val weekdayHeaderH = 26f
        val gridCellsTop = bodyTop + weekdayHeaderH
        val cellW = gridW / 7f
        val cellH = (bodyBottom - gridCellsTop) / weekRows

        // Subtle big watermark month number ("01" .. "12") centered in grid
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = watermarkColor
            textSize = 215f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val wmCenterX = gridLeft + gridW / 2f
        val wmBaseline = gridCellsTop + (bodyBottom - gridCellsTop) / 2f + 72f
        canvas.drawText("%02d".format(Locale.US, sheet.month), wmCenterX, wmBaseline, watermarkPaint)

        // Weekday Header Row
        val headerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#555555")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val weekdayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        for (col in 0..6) {
            val left = gridLeft + col * cellW
            val rect = RectF(left, bodyTop, left + cellW, gridCellsTop)
            val isWeekend = col == 0 || col == 6
            if (isWeekend) {
                headerFillPaint.color = crimson
                canvas.drawRect(rect, headerFillPaint)
            }
            canvas.drawRect(rect, borderPaint)
            weekdayTextPaint.color = if (isWeekend) Color.WHITE else darkText
            canvas.drawText(WEEKDAY_HEADERS[col], rect.centerX(), bodyTop + 17f, weekdayTextPaint)
        }

        // Day Cells
        val dayNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 18.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val lunarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8.5f
            textAlign = Paint.Align.RIGHT
        }
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            textSize = 13f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val cellLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#777777")
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        val highlightBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val highlightFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = noteHighlightBg
            style = Paint.Style.FILL
        }

        val dayByDate = sheet.days.associateBy { it.date.dayOfMonth }
        for (row in 0 until weekRows) {
            for (col in 0..6) {
                val slot = row * 7 + col
                val dayNum = slot - firstCol + 1
                val left = gridLeft + col * cellW
                val top = gridCellsTop + row * cellH
                val rect = RectF(left, top, left + cellW, top + cellH)
                val summary = dayByDate[dayNum]
                val hasNotes = summary != null && !sheet.notesByDay[dayNum].isNullOrEmpty()

                if (hasNotes) {
                    canvas.drawRect(rect, highlightFillPaint)
                }
                canvas.drawRect(rect, cellLinePaint)

                if (summary != null) {
                    val isWeekend = col == 0 || col == 6
                    val holidayInfo = RegionalHolidayEngine.resolve(summary.date, sheet.language)
                    val isRestDay = holidayInfo.badgeKind == HolidayBadgeKind.STATUTORY_REST
                    val isWorkMakeup = holidayInfo.badgeKind == HolidayBadgeKind.MAKEUP_WORKDAY

                    dayNumPaint.color = if (isWeekend || isRestDay) crimson else darkText
                    canvas.drawText(dayNum.toString(), left + 6f, top + 20f, dayNumPaint)

                    // Top-right marker: red * for notes, plus 休/班 badge if statutory
                    if (hasNotes) {
                        canvas.drawText("*", rect.right - 5f, top + 14f, starPaint)
                    } else if (isRestDay || isWorkMakeup) {
                        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (isRestDay) crimson else Color.parseColor("#555555")
                            textSize = 8f
                            textAlign = Paint.Align.RIGHT
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        }
                        canvas.drawText(if (isRestDay) "休" else "班", rect.right - 5f, top + 13f, badgePaint)
                    }

                    // Solar term / Festival / Holiday label below day number
                    val label: String? = holidayInfo.holidayName?.takeIf { it.isNotBlank() }
                        ?: summary.marker?.takeIf { it.isNotBlank() }
                    if (!label.isNullOrBlank()) {
                        markerPaint.color = if (isRestDay) crimson else darkText
                        val clipped = ellipsizeText(label, markerPaint, cellW - 10f)
                        canvas.drawText(clipped, left + 6f, top + 33f, markerPaint)
                    }

                    // Bottom-right lunar date
                    lunarPaint.color = if (isWeekend || isRestDay) crimson else mutedText
                    canvas.drawText(summary.lunarDayText, rect.right - 5f, rect.bottom - 5f, lunarPaint)

                    if (hasNotes) {
                        canvas.drawRect(
                            RectF(rect.left + 1.2f, rect.top + 1.2f, rect.right - 1.2f, rect.bottom - 1.2f),
                            highlightBorderPaint,
                        )
                    }
                }
            }
        }

        // --- Right Notes & Reminders Card ---
        val cardRect = RectF(rightCardLeft, bodyTop, rightCardRight, bodyBottom)
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 1.1f
        }
        canvas.drawRoundRect(cardRect, 12f, 12f, cardBgPaint)
        canvas.drawRoundRect(cardRect, 12f, 12f, cardBorderPaint)

        val cardTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#777777")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("NOTES & REMINDERS", cardRect.centerX(), bodyTop + 20f, cardTitlePaint)

        val footerHeight = 20f
        val ledgerBoxHeight = if (sheet.includeLedgerSummary) 72f else 0f
        val notesAreaTop = bodyTop + 30f
        val notesAreaBottom = bodyBottom - footerHeight - ledgerBoxHeight - (if (sheet.includeLedgerSummary) 8f else 4f)
        val lineStep = 18.5f

        val ruleLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = noteRuleLine
            strokeWidth = 0.7f
        }
        var ruleY = notesAreaTop + lineStep
        while (ruleY <= notesAreaBottom) {
            canvas.drawLine(rightCardLeft + 10f, ruleY, rightCardRight - 10f, ruleY, ruleLinePaint)
            ruleY += lineStep
        }

        // Render Notes into lines
        val dayPrefixPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = crimson
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val noteBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 9.0f
        }
        val maxTextW = rightCardW - 22f
        val maxLines = ((notesAreaBottom - notesAreaTop) / lineStep).toInt().coerceAtLeast(1)

        val renderedLines = mutableListOf<Pair<String, String>>() // (redPrefix, normalText)
        sheet.notesByDay.toSortedMap().forEach { (dayNum, dayNotes) ->
            dayNotes.forEach { note ->
                val prefix = "${dayNum}日："
                val fullContent = buildString {
                    append(note.title.trim())
                    if (note.content.isNotBlank() && note.content.trim() != note.title.trim()) {
                        if (isNotEmpty()) append(" · ")
                        append(note.content.trim().replace("\n", " "))
                    }
                }.ifBlank { note.tag }
                val prefixW = dayPrefixPaint.measureText(prefix)
                val wrapped = wrapText(fullContent, noteBodyPaint, maxTextW - prefixW, maxTextW)
                wrapped.forEachIndexed { lineIdx, seg ->
                    renderedLines.add(if (lineIdx == 0) prefix to seg else "" to seg)
                }
            }
        }

        renderedLines.take(maxLines).forEachIndexed { idx, (prefix, body) ->
            val y = notesAreaTop + (idx + 1) * lineStep - 4.5f
            if (prefix.isNotEmpty()) {
                canvas.drawText(prefix, rightCardLeft + 11f, y, dayPrefixPaint)
                val pw = dayPrefixPaint.measureText(prefix)
                canvas.drawText(body, rightCardLeft + 11f + pw, y, noteBodyPaint)
            } else {
                canvas.drawText(body, rightCardLeft + 11f, y, noteBodyPaint)
            }
        }

        // Optional Monthly Ledger Summary Box
        if (sheet.includeLedgerSummary) {
            val boxTop = notesAreaBottom + 6f
            val boxBottom = bodyBottom - footerHeight - 2f
            val boxRect = RectF(rightCardLeft + 10f, boxTop, rightCardRight - 10f, boxBottom)
            val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ledgerBoxBg }
            val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ledgerBoxBorder
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            }
            canvas.drawRoundRect(boxRect, 7f, 7f, boxFill)
            canvas.drawRoundRect(boxRect, 7f, 7f, boxStroke)

            val sym = sheet.currency.symbol
            val net = sheet.monthIncomeCents - sheet.monthExpenseCents
            val boxTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = crimson
                textSize = 8.8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = darkText
                textSize = 8.5f
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 8.5f
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("当月总账汇总（${sheet.monthEntryCount}笔）", boxRect.left + 8f, boxTop + 14f, boxTitlePaint)

            canvas.drawText("收入", boxRect.left + 8f, boxTop + 30f, rowPaint)
            valPaint.color = greenIncome
            canvas.drawText("+${ExportFileActions.formatMoneyYuan(sheet.monthIncomeCents, sym)}", boxRect.right - 8f, boxTop + 30f, valPaint)

            canvas.drawText("支出", boxRect.left + 8f, boxTop + 45f, rowPaint)
            valPaint.color = crimson
            canvas.drawText("-${ExportFileActions.formatMoneyYuan(sheet.monthExpenseCents, sym)}", boxRect.right - 8f, boxTop + 45f, valPaint)

            canvas.drawText("结余", boxRect.left + 8f, boxTop + 60f, rowPaint)
            valPaint.color = darkText
            canvas.drawText(ExportFileActions.formatMoneyYuan(net, sym), boxRect.right - 8f, boxTop + 60f, valPaint)
        }

        // Card Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#888888")
            textSize = 8.2f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText("EFFICIENCY IS KEY", cardRect.centerX(), bodyBottom - 7f, footerPaint)
    }

    // -------------------------------------------------------------------------
    // 2. Word (.docx) Generator — A4 Landscape, 12 pages = 1 page per month
    // -------------------------------------------------------------------------
    private fun writeDocx(sheets: List<MonthlyCalendarSheetData>, target: File) {
        val bodyXml = StringBuilder()
        sheets.forEachIndexed { idx, sheet ->
            if (idx > 0) {
                bodyXml.append("""<w:p><w:r><w:br w:type="page"/></w:r></w:p>""")
            }
            bodyXml.append(buildDocxMonthXml(sheet))
        }

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    $bodyXml
    <w:sectPr>
      <w:pgSz w:w="16838" w:h="11906" w:orient="landscape"/>
      <w:pgMar w:top="540" w:right="540" w:bottom="540" w:left="540" w:header="240" w:footer="240" w:gutter="0"/>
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

    private fun buildDocxMonthXml(sheet: MonthlyCalendarSheetData): String {
        val esc = OfficeXmlHelper::escapeXml
        val cnMonth = CHINESE_MONTHS[sheet.month - 1]
        val enMonth = ENGLISH_MONTHS[sheet.month - 1]
        val zodiacPhrase = "${sheet.zodiac.take(1)}年行大运"

        val sb = StringBuilder()
        // Header table: Left year/lunar + Right month title
        sb.append(
            """
            <w:tbl>
              <w:tblPr><w:tblW w:w="15758" w:type="dxa"/><w:tblBorders><w:top w:val="none"/><w:left w:val="none"/><w:bottom w:val="single" w:sz="8" w:color="D62044"/><w:right w:val="none"/><w:insideH w:val="none"/><w:insideV w:val="none"/></w:tblBorders></w:tblPr>
              <w:tr>
                <w:tc><w:tcPr><w:tcW w:w="9500" w:type="dxa"/></w:tcPr>
                  <w:p><w:pPr><w:spacing w:after="60"/></w:pPr>
                    <w:r><w:rPr><w:b/><w:color w:val="D62044"/><w:sz w:val="56"/></w:rPr><w:t>${sheet.year}  </w:t></w:r>
                    <w:r><w:rPr><w:b/><w:color w:val="D62044"/><w:sz w:val="22"/></w:rPr><w:t>${esc(sheet.lunarYearLabel)} · ${esc(zodiacPhrase)}</w:t></w:r>
                  </w:p>
                </w:tc>
                <w:tc><w:tcPr><w:tcW w:w="6258" w:type="dxa"/><w:vAlign w:val="bottom"/></w:tcPr>
                  <w:p><w:pPr><w:jc w:val="right"/><w:spacing w:after="60"/></w:pPr>
                    <w:r><w:rPr><w:b/><w:color w:val="D62044"/><w:sz w:val="40"/></w:rPr><w:t>${esc(cnMonth)} ${esc(enMonth)}</w:t></w:r>
                  </w:p>
                </w:tc>
              </w:tr>
            </w:tbl>
            <w:p><w:pPr><w:spacing w:before="80" w:after="80"/></w:pPr></w:p>
            """.trimIndent(),
        )

        // Calendar 7 cols + 1 right notes col (8 columns total; notes col vertically merged!)
        val firstDay = LocalDate.of(sheet.year, sheet.month, 1)
        val firstCol = sundayFirstIndex(firstDay.dayOfWeek)
        val weekRows = if (firstCol + sheet.days.size > 35) 6 else 5
        val dayByDate = sheet.days.associateBy { it.date.dayOfMonth }
        val dayColW = 1660 // 7 * 1660 = 11620
        val notesColW = 4138 // total = 15758 dxa
        val rowHeightDxa = if (weekRows == 6) 1320 else 1580

        sb.append(
            """
            <w:tbl>
              <w:tblPr>
                <w:tblW w:w="15758" w:type="dxa"/>
                <w:tblBorders>
                  <w:top w:val="single" w:sz="6" w:color="555555"/>
                  <w:left w:val="single" w:sz="6" w:color="555555"/>
                  <w:bottom w:val="single" w:sz="6" w:color="555555"/>
                  <w:right w:val="single" w:sz="6" w:color="555555"/>
                  <w:insideH w:val="single" w:sz="4" w:color="888888"/>
                  <w:insideV w:val="single" w:sz="4" w:color="888888"/>
                </w:tblBorders>
              </w:tblPr>
            """.trimIndent(),
        )

        // Header row
        sb.append("<w:tr><w:trPr><w:trHeight w:val=\"420\" w:hRule=\"atLeast\"/></w:trPr>")
        WEEKDAY_HEADERS.forEachIndexed { col, title ->
            val isWeekend = col == 0 || col == 6
            val shd = if (isWeekend) """<w:shd w:val="clear" w:fill="D62044"/>""" else ""
            val txtColor = if (isWeekend) "FFFFFF" else "222222"
            sb.append(
                """<w:tc><w:tcPr><w:tcW w:w="$dayColW" w:type="dxa"/>$shd<w:vAlign w:val="center"/></w:tcPr>
                  <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="40" w:after="40"/></w:pPr>
                    <w:r><w:rPr><w:b/><w:color w:val="$txtColor"/><w:sz w:val="18"/></w:rPr><w:t>${esc(title)}</w:t></w:r>
                  </w:p></w:tc>""",
            )
        }
        sb.append(
            """<w:tc><w:tcPr><w:tcW w:w="$notesColW" w:type="dxa"/><w:shd w:val="clear" w:fill="FAF7F5"/><w:vAlign w:val="center"/></w:tcPr>
              <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="40" w:after="40"/></w:pPr>
                <w:r><w:rPr><w:b/><w:color w:val="666666"/><w:sz w:val="18"/></w:rPr><w:t>NOTES &amp; REMINDERS</w:t></w:r>
              </w:p></w:tc></w:tr>""",
        )

        // Week rows
        for (row in 0 until weekRows) {
            sb.append("<w:tr><w:trPr><w:trHeight w:val=\"$rowHeightDxa\" w:hRule=\"atLeast\"/></w:trPr>")
            for (col in 0..6) {
                val dayNum = row * 7 + col - firstCol + 1
                val summary = dayByDate[dayNum]
                val hasNotes = summary != null && !sheet.notesByDay[dayNum].isNullOrEmpty()
                val shd = if (hasNotes) """<w:shd w:val="clear" w:fill="FFF0F5"/>""" else ""
                sb.append("""<w:tc><w:tcPr><w:tcW w:w="$dayColW" w:type="dxa"/>$shd</w:tcPr>""")
                if (summary != null) {
                    val isWeekend = col == 0 || col == 6
                    val holidayInfo = RegionalHolidayEngine.resolve(summary.date, sheet.language)
                    val isRest = holidayInfo.badgeKind == HolidayBadgeKind.STATUTORY_REST
                    val numColor = if (isWeekend || isRest) "D62044" else "222222"
                    val starSuffix = if (hasNotes) " *" else ""
                    val label = holidayInfo.holidayName?.takeIf { it.isNotBlank() }
                        ?: summary.marker?.takeIf { it.isNotBlank() }
                        ?: ""
                    sb.append(
                        """<w:p><w:pPr><w:spacing w:before="20" w:after="20"/></w:pPr>
                          <w:r><w:rPr><w:b/><w:color w:val="$numColor"/><w:sz w:val="28"/></w:rPr><w:t>$dayNum</w:t></w:r>
                          <w:r><w:rPr><w:b/><w:color w:val="D62044"/><w:sz w:val="22"/></w:rPr><w:t>$starSuffix</w:t></w:r>
                        </w:p>""",
                    )
                    if (label.isNotBlank()) {
                        sb.append(
                            """<w:p><w:pPr><w:spacing w:before="0" w:after="20"/></w:pPr>
                              <w:r><w:rPr><w:b/><w:color w:val="${if (isRest) "D62044" else "333333"}"/><w:sz w:val="16"/></w:rPr><w:t>${esc(label)}</w:t></w:r>
                            </w:p>""",
                        )
                    }
                    sb.append(
                        """<w:p><w:pPr><w:jc w:val="right"/><w:spacing w:before="40" w:after="0"/></w:pPr>
                          <w:r><w:rPr><w:color w:val="${if (isWeekend || isRest) "D62044" else "666666"}"/><w:sz w:val="16"/></w:rPr><w:t>${esc(summary.lunarDayText)}</w:t></w:r>
                        </w:p>""",
                    )
                } else {
                    sb.append("<w:p/>")
                }
                sb.append("</w:tc>")
            }

            // Right Notes column (vMerge restart on row 0, continue on rows 1..)
            if (row == 0) {
                sb.append("""<w:tc><w:tcPr><w:tcW w:w="$notesColW" w:type="dxa"/><w:vMerge w:val="restart"/></w:tcPr>""")
                val noteItems = sheet.notesByDay.toSortedMap().flatMap { (d, list) ->
                    list.map { note ->
                        val text = buildString {
                            append(note.title.trim())
                            if (note.content.isNotBlank() && note.content.trim() != note.title.trim()) {
                                if (isNotEmpty()) append(" · ")
                                append(note.content.trim().replace("\n", " "))
                            }
                        }.ifBlank { note.tag }
                        d to text
                    }
                }
                if (noteItems.isEmpty()) {
                    sb.append("""<w:p><w:r><w:rPr><w:color w:val="999999"/><w:sz w:val="17"/></w:rPr><w:t>本月暂无日程记事</w:t></w:r></w:p>""")
                } else {
                    noteItems.forEach { (d, text) ->
                        sb.append(
                            """<w:p><w:pPr><w:spacing w:before="40" w:after="40"/></w:pPr>
                              <w:r><w:rPr><w:b/><w:color w:val="D62044"/><w:sz w:val="17"/></w:rPr><w:t>${d}日：</w:t></w:r>
                              <w:r><w:rPr><w:color w:val="222222"/><w:sz w:val="17"/></w:rPr><w:t>${esc(text)}</w:t></w:r>
                            </w:p>""",
                        )
                    }
                }
                if (sheet.includeLedgerSummary) {
                    val sym = sheet.currency.symbol
                    val net = sheet.monthIncomeCents - sheet.monthExpenseCents
                    sb.append(
                        """<w:p><w:pPr><w:spacing w:before="140" w:after="40"/></w:pPr>
                          <w:r><w:rPr><w:b/><w:color w:val="D62044"/><w:sz w:val="18"/></w:rPr><w:t>【当月总账汇总（${sheet.monthEntryCount}笔）】</w:t></w:r>
                        </w:p>
                        <w:p><w:pPr><w:spacing w:before="20" w:after="20"/></w:pPr>
                          <w:r><w:rPr><w:color w:val="1B7A43"/><w:sz w:val="17"/></w:rPr><w:t>收入：+${esc(ExportFileActions.formatMoneyYuan(sheet.monthIncomeCents, sym))}</w:t></w:r>
                        </w:p>
                        <w:p><w:pPr><w:spacing w:before="20" w:after="20"/></w:pPr>
                          <w:r><w:rPr><w:color w:val="D62044"/><w:sz w:val="17"/></w:rPr><w:t>支出：-${esc(ExportFileActions.formatMoneyYuan(sheet.monthExpenseCents, sym))}</w:t></w:r>
                        </w:p>
                        <w:p><w:pPr><w:spacing w:before="20" w:after="20"/></w:pPr>
                          <w:r><w:rPr><w:b/><w:color w:val="222222"/><w:sz w:val="17"/></w:rPr><w:t>结余：${esc(ExportFileActions.formatMoneyYuan(net, sym))}</w:t></w:r>
                        </w:p>""",
                    )
                }
                sb.append("</w:tc>")
            } else {
                sb.append("""<w:tc><w:tcPr><w:tcW w:w="$notesColW" w:type="dxa"/><w:vMerge/></w:tcPr><w:p/></w:tc>""")
            }
            sb.append("</w:tr>")
        }
        sb.append("</w:tbl>")
        return sb.toString()
    }

    // -------------------------------------------------------------------------
    // 3. Excel (.xlsx) Generator — 12 sheets (01月..12月), A4 Landscape 1-page fit
    // -------------------------------------------------------------------------
    private fun writeXlsx(sheets: List<MonthlyCalendarSheetData>, target: File) {
        val entries = linkedMapOf<String, String>()
        val contentTypes = StringBuilder(
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
""",
        )
        val workbookSheets = StringBuilder()
        val workbookRels = StringBuilder(
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
""",
        )

        sheets.forEachIndexed { idx, sheet ->
            val sheetNum = idx + 1
            val sheetName = "%02d月".format(Locale.US, sheet.month)
            contentTypes.append("""  <Override PartName="/xl/worksheets/sheet$sheetNum.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""" + "\n")
            workbookSheets.append("""    <sheet name="$sheetName" sheetId="$sheetNum" r:id="rId$sheetNum"/>""" + "\n")
            workbookRels.append("""  <Relationship Id="rId$sheetNum" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet$sheetNum.xml"/>""" + "\n")
            entries["xl/worksheets/sheet$sheetNum.xml"] = buildXlsxMonthSheet(sheet)
        }
        contentTypes.append("</Types>")
        workbookRels.append("</Relationships>")

        val workbookXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
$workbookSheets  </sheets>
</workbook>"""

        entries["[Content_Types].xml"] = contentTypes.toString()
        entries["_rels/.rels"] = XLSX_ROOT_RELS
        entries["xl/_rels/workbook.xml.rels"] = workbookRels.toString()
        entries["xl/workbook.xml"] = workbookXml
        entries["xl/styles.xml"] = XLSX_CALENDAR_STYLES
        OfficeXmlHelper.writeZip(target, entries)
    }

    private fun buildXlsxMonthSheet(sheet: MonthlyCalendarSheetData): String {
        val esc = OfficeXmlHelper::escapeXml
        val cnMonth = CHINESE_MONTHS[sheet.month - 1]
        val enMonth = ENGLISH_MONTHS[sheet.month - 1]
        val firstDay = LocalDate.of(sheet.year, sheet.month, 1)
        val firstCol = sundayFirstIndex(firstDay.dayOfWeek)
        val weekRows = if (firstCol + sheet.days.size > 35) 6 else 5
        val dayByDate = sheet.days.associateBy { it.date.dayOfMonth }

        val notesText = buildString {
            sheet.notesByDay.toSortedMap().forEach { (d, list) ->
                list.forEach { note ->
                    if (isNotEmpty()) append("\n")
                    append("${d}日：${note.title.trim()}")
                    if (note.content.isNotBlank() && note.content.trim() != note.title.trim()) {
                        append(" · ${note.content.trim().replace("\n", " ")}")
                    }
                }
            }
            if (isEmpty()) append("本月暂无日程记事")
            if (sheet.includeLedgerSummary) {
                val sym = sheet.currency.symbol
                val net = sheet.monthIncomeCents - sheet.monthExpenseCents
                append("\n\n【当月总账汇总（${sheet.monthEntryCount}笔）】")
                append("\n收入：+${ExportFileActions.formatMoneyYuan(sheet.monthIncomeCents, sym)}")
                append("\n支出：-${ExportFileActions.formatMoneyYuan(sheet.monthExpenseCents, sym)}")
                append("\n结余：${ExportFileActions.formatMoneyYuan(net, sym)}")
            }
        }

        val rowsXml = StringBuilder()
        // Row 1: Title row
        rowsXml.append(
            """    <row r="1" ht="32" customHeight="1">
      <c r="A1" t="inlineStr" s="1"><is><t>${sheet.year}  ${esc(sheet.lunarYearLabel)} · ${esc(sheet.zodiac.take(1))}年行大运</t></is></c>
      <c r="F1" t="inlineStr" s="1"><is><t>${esc(cnMonth)} ${esc(enMonth)}</t></is></c>
    </row>
""",
        )
        // Row 2: Weekday headers + NOTES & REMINDERS
        rowsXml.append("""    <row r="2" ht="24" customHeight="1">""" + "\n")
        WEEKDAY_HEADERS.forEachIndexed { col, title ->
            val style = if (col == 0 || col == 6) 2 else 3
            rowsXml.append("""      <c r="${OfficeXmlHelper.colRef(col, 2)}" t="inlineStr" s="$style"><is><t>${esc(title)}</t></is></c>""" + "\n")
        }
        rowsXml.append("""      <c r="H2" t="inlineStr" s="3"><is><t>NOTES &amp; REMINDERS</t></is></c>""" + "\n")
        rowsXml.append("    </row>\n")

        // Rows 3..(2+weekRows): Calendar weeks
        val rowHeight = if (weekRows == 6) 66 else 78
        for (row in 0 until weekRows) {
            val excelRow = row + 3
            rowsXml.append("""    <row r="$excelRow" ht="$rowHeight" customHeight="1">""" + "\n")
            for (col in 0..6) {
                val dayNum = row * 7 + col - firstCol + 1
                val summary = dayByDate[dayNum]
                val hasNotes = summary != null && !sheet.notesByDay[dayNum].isNullOrEmpty()
                val isWeekend = col == 0 || col == 6
                val style = when {
                    hasNotes -> 5
                    isWeekend -> 6
                    else -> 4
                }
                val cellText = if (summary != null) {
                    val holidayInfo = RegionalHolidayEngine.resolve(summary.date, sheet.language)
                    val label = holidayInfo.holidayName?.takeIf { it.isNotBlank() }
                        ?: summary.marker?.takeIf { it.isNotBlank() }
                        ?: ""
                    buildString {
                        append(dayNum)
                        if (hasNotes) append(" *")
                        if (label.isNotBlank()) append("\n$label")
                        append("\n${summary.lunarDayText}")
                    }
                } else {
                    ""
                }
                rowsXml.append("""      <c r="${OfficeXmlHelper.colRef(col, excelRow)}" t="inlineStr" s="$style"><is><t>${esc(cellText)}</t></is></c>""" + "\n")
            }
            if (row == 0) {
                rowsXml.append("""      <c r="H$excelRow" t="inlineStr" s="4"><is><t>${esc(notesText)}</t></is></c>""" + "\n")
            } else {
                rowsXml.append("""      <c r="H$excelRow" s="4"/>""" + "\n")
            }
            rowsXml.append("    </row>\n")
        }

        val lastRow = weekRows + 2
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetPr><pageSetUpPr fitToPage="1"/></sheetPr>
  <cols>
    <col min="1" max="7" width="15" customWidth="1"/>
    <col min="8" max="8" width="34" customWidth="1"/>
  </cols>
  <sheetData>
$rowsXml  </sheetData>
  <mergeCells count="3">
    <mergeCell ref="A1:E1"/>
    <mergeCell ref="F1:H1"/>
    <mergeCell ref="H3:H$lastRow"/>
  </mergeCells>
  <pageMargins left="0.3" right="0.3" top="0.3" bottom="0.3" header="0.2" footer="0.2"/>
  <pageSetup paperSize="9" orientation="landscape" fitToWidth="1" fitToHeight="1"/>
</worksheet>"""
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private fun sundayFirstIndex(dayOfWeek: DayOfWeek): Int = when (dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun wrapText(text: String, paint: Paint, firstLineMaxW: Float, nextLineMaxW: Float): List<String> {
        if (text.isEmpty()) return listOf("")
        val result = mutableListOf<String>()
        var idx = 0
        var isFirst = true
        while (idx < text.length) {
            val limit = if (isFirst) firstLineMaxW.coerceAtLeast(36f) else nextLineMaxW.coerceAtLeast(36f)
            var end = idx + 1
            while (end <= text.length && paint.measureText(text, idx, end) <= limit) {
                end++
            }
            val takeEnd = (end - 1).coerceAtLeast(idx + 1)
            result.add(text.substring(idx, takeEnd))
            idx = takeEnd
            isFirst = false
        }
        return result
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
  <w:docDefaults>
    <w:rPrDefault>
      <w:rPr>
        <w:rFonts w:ascii="Calibri" w:hAnsi="Calibri" w:eastAsia="Microsoft YaHei"/>
        <w:sz w:val="20"/>
      </w:rPr>
    </w:rPrDefault>
  </w:docDefaults>
</w:styles>"""

    private const val XLSX_ROOT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    // Styles: 0=default, 1=title(crimson bold), 2=weekendHeader(white on crimson), 3=weekdayHeader(bold), 4=dayCell(wrap top), 5=noteHighlight(pink), 6=weekendCell(crimson text)
    private const val XLSX_CALENDAR_STYLES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="4">
    <font><sz val="10"/><color rgb="FF222222"/><name val="Microsoft YaHei"/></font>
    <font><b/><sz val="16"/><color rgb="FFD62044"/><name val="Microsoft YaHei"/></font>
    <font><b/><sz val="10"/><color rgb="FFFFFFFF"/><name val="Microsoft YaHei"/></font>
    <font><b/><sz val="10"/><color rgb="FFD62044"/><name val="Microsoft YaHei"/></font>
  </fonts>
  <fills count="4">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFD62044"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFFFF0F5"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FF777777"/></left>
      <right style="thin"><color rgb="FF777777"/></right>
      <top style="thin"><color rgb="FF777777"/></top>
      <bottom style="thin"><color rgb="FF777777"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="7">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1" applyAlignment="1"><alignment vertical="center"/></xf>
    <xf numFmtId="0" fontId="2" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment vertical="top" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="3" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="top" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="3" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment vertical="top" wrapText="1"/></xf>
  </cellXfs>
</styleSheet>"""
}
