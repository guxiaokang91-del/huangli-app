package com.example.huangli.ui.ledger

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import java.io.File
import java.time.LocalDate
import java.util.Locale

object LedgerCsvExporter {

    fun buildCsvContent(
        entries: List<LedgerEntry>,
        runningBalances: Map<String, Long>,
        currency: LedgerCurrency = LedgerCurrency.CNY,
    ): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Excel / WPS opens CJK characters cleanly
        sb.append('\uFEFF')
        sb.appendLine("日期,时间,所属台账,收支类型,分类,金额(${currency.code}),资金账户,转入账户,结清状态,往来对象,项目标签,凭证单号,备注,本笔后结余(${currency.code})")

        val sorted = entries.sortedWith(
            compareBy<LedgerEntry> { it.date }
                .thenBy { it.timeText.ifBlank { "00:00" } }
                .thenBy { it.createdAtEpochMillis },
        )
        for (e in sorted) {
            val signedYuan = when (e.type) {
                LedgerEntryType.INCOME -> formatPlainYuan(e.amountCents)
                LedgerEntryType.EXPENSE -> "-${formatPlainYuan(e.amountCents)}"
                LedgerEntryType.TRANSFER -> formatPlainYuan(e.amountCents)
            }
            val runBal = runningBalances[e.id]?.let(::formatPlainYuan).orEmpty()
            val cols = listOf(
                e.date.toString(),
                e.timeText,
                e.bookName,
                e.type.displayName,
                e.category,
                signedYuan,
                e.account,
                e.targetAccount,
                e.settleStatus.displayName,
                e.counterparty,
                e.projectTag,
                e.voucherNo,
                e.note,
                runBal,
            )
            sb.appendLine(cols.joinToString(",") { escapeCsv(it) })
        }
        return sb.toString()
    }

    fun exportAndShare(
        context: Context,
        bookLabel: String,
        entries: List<LedgerEntry>,
        runningBalances: Map<String, Long>,
        currency: LedgerCurrency = LedgerCurrency.CNY,
    ) {
        if (entries.isEmpty()) {
            Toast.makeText(context, "当前范围暂无台账记录可导出", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeBook = bookLabel.replace(Regex("""[^\p{L}\p{N}_-]"""), "_").ifBlank { "台账" }
            val file = File(dir, "每日黄历_${safeBook}_${LocalDate.now()}.csv")
            file.writeText(buildCsvContent(entries, runningBalances, currency), Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "台账明细导出 - $bookLabel")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(sendIntent, "导出并分享台账表格 (CSV/Excel)")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.onFailure {
            Toast.makeText(context, "导出失败，请稍后重试", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatPlainYuan(cents: Long): String = "%.2f".format(Locale.US, cents / 100.0)

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\r\n", " ").replace('\n', ' ')
        return if (clean.contains(',') || clean.contains('"')) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }
}
