package com.example.huangli.ui.common

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huangli.data.AppContainer
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.export.AnnualCalendarExporter
import com.example.huangli.export.AnnualLedgerExporter
import com.example.huangli.export.ExportFileActions
import com.example.huangli.export.PrintableExportFormat
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import kotlinx.coroutines.launch

@Composable
fun AnnualCalendarExportDialog(
    initialYear: Int,
    notes: List<CalendarNote>,
    ledgerEntries: List<LedgerEntry>,
    currency: LedgerCurrency,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var year by remember { mutableIntStateOf(initialYear) }
    var selectedFormat by remember { mutableStateOf(PrintableExportFormat.PDF) }
    var includeLedgerSummary by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    val yearNoteCount = remember(notes, year) { notes.count { it.date.year == year } }
    val yearLedgerCount = remember(ledgerEntries, year) { ledgerEntries.count { it.date.year == year } }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = {
            Text(
                text = "年度月历导出与打印",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "A4 横向一页一月（共 12 页），左侧公历农历与节气节日，右侧同步当月日程记事。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Year selector
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = { if (year > 1950) year-- }, enabled = !busy) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "上一年")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${year} 年全年月历",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "含记事 ${yearNoteCount} 条 · 账单 ${yearLedgerCount} 笔",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { if (year < 2099) year++ }, enabled = !busy) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "下一年")
                        }
                    }
                }

                // Format picker
                Text(
                    text = "选择导出格式",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrintableExportFormat.entries.forEach { fmt ->
                        val active = selectedFormat == fmt
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !busy) { selectedFormat = fmt },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = fmt.shortLabel,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // Optional monthly ledger summary checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !busy) { includeLedgerSummary = !includeLedgerSummary }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = includeLedgerSummary,
                        onCheckedChange = { if (!busy) includeLedgerSummary = it },
                    )
                    Column {
                        Text(
                            text = "同时打印当月总账汇总",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "在每页右侧记事栏下方展示当月收入、支出与结余",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (busy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("正在生成 ${year} 年 12 个月 A4 排版…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            runCatching {
                                AnnualCalendarExporter.export(
                                    context = context,
                                    year = year,
                                    format = PrintableExportFormat.PDF,
                                    almanacRepository = AppContainer.almanacRepository,
                                    notes = notes,
                                    ledgerEntries = ledgerEntries,
                                    currency = currency,
                                    includeLedgerSummary = includeLedgerSummary,
                                    language = language,
                                )
                            }.onSuccess { pdfFile ->
                                busy = false
                                onDismiss()
                                ExportFileActions.printPdfFile(
                                    context = context,
                                    pdfFile = pdfFile,
                                    jobName = "每日黄历_${year}年度月历",
                                    landscape = true,
                                    pageCount = 12,
                                )
                            }.onFailure { err ->
                                busy = false
                                Toast.makeText(context, "打印准备失败：${err.message ?: "请重试"}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("直接打印")
                }

                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            runCatching {
                                AnnualCalendarExporter.export(
                                    context = context,
                                    year = year,
                                    format = selectedFormat,
                                    almanacRepository = AppContainer.almanacRepository,
                                    notes = notes,
                                    ledgerEntries = ledgerEntries,
                                    currency = currency,
                                    includeLedgerSummary = includeLedgerSummary,
                                    language = language,
                                )
                            }.onSuccess { file ->
                                busy = false
                                onDismiss()
                                ExportFileActions.shareFile(
                                    context = context,
                                    file = file,
                                    mimeType = selectedFormat.mimeType,
                                    subject = "${year}年度月历 (${selectedFormat.shortLabel})",
                                    chooserTitle = "导出/保存 ${year}年度月历 (${selectedFormat.shortLabel})",
                                )
                            }.onFailure { err ->
                                busy = false
                                Toast.makeText(context, "导出失败：${err.message ?: "请重试"}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ) {
                    Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("导出${selectedFormat.shortLabel}")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun AnnualLedgerExportDialog(
    initialYear: Int,
    bookLabel: String,
    entries: List<LedgerEntry>,
    currency: LedgerCurrency,
    onExportCsv: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var year by remember { mutableIntStateOf(initialYear) }
    var selectedFormat by remember { mutableStateOf(PrintableExportFormat.PDF) }
    var busy by remember { mutableStateOf(false) }

    val yearCount = remember(entries, year) { entries.count { it.date.year == year } }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = {
            Text(
                text = "年度账单明细打印与导出",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "A4 竖向排版，包含年度总览、12 个月收支汇总表及逐笔账单明细（当前范围：$bookLabel）。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Year selector
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = { if (year > 1950) year-- }, enabled = !busy) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "上一年")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${year} 年度账单明细",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "本年度共 ${yearCount} 笔记录（${currency.code}）",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { if (year < 2099) year++ }, enabled = !busy) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "下一年")
                        }
                    }
                }

                // Format picker
                Text(
                    text = "选择导出格式",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PrintableExportFormat.entries.forEach { fmt ->
                        val active = selectedFormat == fmt
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !busy) { selectedFormat = fmt },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = fmt.shortLabel,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // Quick CSV link for power users
                TextButton(
                    enabled = !busy,
                    onClick = {
                        onDismiss()
                        onExportCsv()
                    },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("仅导出原始 CSV 流水表", style = MaterialTheme.typography.labelMedium)
                }

                if (busy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("正在生成 ${year} 年度账单明细…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            runCatching {
                                AnnualLedgerExporter.export(
                                    context = context,
                                    year = year,
                                    bookLabel = bookLabel,
                                    allEntries = entries,
                                    currency = currency,
                                    format = PrintableExportFormat.PDF,
                                )
                            }.onSuccess { pdfFile ->
                                busy = false
                                onDismiss()
                                ExportFileActions.printPdfFile(
                                    context = context,
                                    pdfFile = pdfFile,
                                    jobName = "每日黄历_${year}年度账单明细",
                                    landscape = false,
                                )
                            }.onFailure { err ->
                                busy = false
                                Toast.makeText(context, "打印准备失败：${err.message ?: "请重试"}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("直接打印")
                }

                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            runCatching {
                                AnnualLedgerExporter.export(
                                    context = context,
                                    year = year,
                                    bookLabel = bookLabel,
                                    allEntries = entries,
                                    currency = currency,
                                    format = selectedFormat,
                                )
                            }.onSuccess { file ->
                                busy = false
                                onDismiss()
                                ExportFileActions.shareFile(
                                    context = context,
                                    file = file,
                                    mimeType = selectedFormat.mimeType,
                                    subject = "${year}年度账单明细 (${selectedFormat.shortLabel})",
                                    chooserTitle = "导出/保存 ${year}年度账单明细 (${selectedFormat.shortLabel})",
                                )
                            }.onFailure { err ->
                                busy = false
                                Toast.makeText(context, "导出失败：${err.message ?: "请重试"}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ) {
                    Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("导出${selectedFormat.shortLabel}")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text("取消") }
        },
    )
}
