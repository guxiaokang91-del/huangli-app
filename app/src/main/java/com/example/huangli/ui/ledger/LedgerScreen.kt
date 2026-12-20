package com.example.huangli.ui.ledger

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.huangli.data.real.LedgerSummaryCalculator
import com.example.huangli.domain.model.AccountBalanceItem
import com.example.huangli.domain.model.CategoryBreakdownItem
import com.example.huangli.domain.model.CounterpartyBreakdownItem
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.LedgerPeriod
import com.example.huangli.domain.model.LedgerSettleStatus
import com.example.huangli.ui.common.AnnualLedgerExportDialog
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.localizedLabel
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class LedgerWorkspaceTab(val label: String) {
    JOURNAL("流水台账"),
    ACCOUNTS("账户资产"),
    RECEIVABLES("应收应付"),
    ANALYTICS("分类与往来"),
}

@Composable
fun LedgerScreen(
    contentPadding: PaddingValues,
    entries: List<LedgerEntry>,
    availableBooks: List<String> = LedgerEntry.PRESET_LEDGER_BOOKS,
    initialAccountBalances: Map<String, Long> = emptyMap(),
    onSave: (LedgerEntry) -> Unit,
    onDelete: (LedgerEntry) -> Unit,
    onMarkSettled: (LedgerEntry) -> Unit = {},
    onAddBook: (String) -> Unit = {},
    onSetInitialAccountBalance: (account: String, cents: Long) -> Unit = { _, _ -> },
    monthlyBudgetCents: Long = 0L,
    onSetMonthlyBudget: (Long) -> Unit = {},
    currency: LedgerCurrency = LedgerCurrency.CNY,
    onSetCurrency: (LedgerCurrency) -> Unit = {},
    autoOpenAddNonce: Int = 0,
    onConsumeAutoOpenAdd: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLedgerCurrency provides currency) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    var anchorDateText by rememberSaveable { mutableStateOf(today.toString()) }
    val anchorDate = LocalDate.parse(anchorDateText)
    var periodName by rememberSaveable { mutableStateOf(LedgerPeriod.MONTH.name) }
    val period = LedgerPeriod.valueOf(periodName)

    var selectedBook by rememberSaveable { mutableStateOf<String?>(null) }
    var activeTabName by rememberSaveable { mutableStateOf(LedgerWorkspaceTab.JOURNAL.name) }
    val activeTab = LedgerWorkspaceTab.valueOf(activeTabName)

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var editingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var showBudgetDialog by rememberSaveable { mutableStateOf(false) }
    var showNewBookDialog by rememberSaveable { mutableStateOf(false) }
    var editingAccountInit by rememberSaveable { mutableStateOf<String?>(null) }
    var viewingPhotoEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCurrencyPicker by rememberSaveable { mutableStateOf(false) }
    var showAnnualExportDialog by rememberSaveable { mutableStateOf(false) }

    var chartTypeName by rememberSaveable { mutableStateOf(LedgerEntryType.EXPENSE.name) }
    val chartType = LedgerEntryType.valueOf(chartTypeName)

    var filterTypeName by rememberSaveable { mutableStateOf("ALL") }
    var filterCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(autoOpenAddNonce) {
        if (autoOpenAddNonce > 0) {
            showCreateDialog = true
            onConsumeAutoOpenAdd()
        }
    }

    val summary = remember(entries, anchorDate, period, selectedBook) {
        LedgerSummaryCalculator.calculate(entries, anchorDate, period, selectedBook)
    }
    val currentMonthSummary = remember(entries, anchorDate, selectedBook) {
        LedgerSummaryCalculator.calculate(entries, anchorDate, LedgerPeriod.MONTH, selectedBook)
    }
    val pendingLedger = remember(entries, selectedBook) {
        LedgerSummaryCalculator.calculatePendingLedger(entries, selectedBook)
    }
    val accountBalances = remember(entries, initialAccountBalances, selectedBook) {
        val scoped = if (selectedBook == null) entries else entries.filter { it.bookName.ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK } == selectedBook }
        LedgerSummaryCalculator.calculateAccountBalances(scoped, initialAccountBalances)
    }
    val recentCounterparties = remember(entries) {
        entries.mapNotNull { it.counterparty.trim().takeIf(String::isNotBlank) }.distinct()
    }

    val editingEntry = remember(entries, editingEntryId) {
        editingEntryId?.let { id -> entries.firstOrNull { it.id == id } }
    }
    val viewingPhotoEntry = remember(entries, viewingPhotoEntryId) {
        viewingPhotoEntryId?.let { id -> entries.firstOrNull { it.id == id } }
    }

    if (viewingPhotoEntry != null && viewingPhotoEntry.localVoucherPhoto.isNotBlank()) {
        VoucherPhotoViewerDialog(
            fileName = viewingPhotoEntry.localVoucherPhoto,
            voucherNo = viewingPhotoEntry.voucherNo,
            onDismiss = { viewingPhotoEntryId = null },
        )
    }

    if (showCreateDialog) {
        LedgerEntryDialog(
            initialDate = if (!today.isBefore(summary.startDate) && !today.isAfter(summary.endDate)) today else anchorDate,
            defaultBookName = selectedBook ?: LedgerEntry.DEFAULT_LEDGER_BOOK,
            availableBooks = availableBooks,
            recentCounterparties = recentCounterparties,
            initialEntry = null,
            onDismiss = { showCreateDialog = false },
            onSave = {
                onSave(it)
                showCreateDialog = false
            },
            onOpenCurrencyPicker = { showCurrencyPicker = true },
        )
    }

    if (editingEntry != null) {
        LedgerEntryDialog(
            initialDate = editingEntry.date,
            defaultBookName = editingEntry.bookName.ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK },
            availableBooks = availableBooks,
            recentCounterparties = recentCounterparties,
            initialEntry = editingEntry,
            onDismiss = { editingEntryId = null },
            onSave = {
                onSave(it)
                editingEntryId = null
            },
            onDelete = {
                onDelete(editingEntry)
                editingEntryId = null
            },
            onOpenCurrencyPicker = { showCurrencyPicker = true },
        )
    }

    if (showAnnualExportDialog) {
        val scopedEntries = remember(entries, selectedBook) {
            selectedBook?.let { b -> entries.filter { it.bookName == b } } ?: entries
        }
        AnnualLedgerExportDialog(
            initialYear = anchorDate.year,
            bookLabel = selectedBook ?: "全部台账",
            entries = scopedEntries,
            currency = currency,
            onExportCsv = {
                LedgerCsvExporter.exportAndShare(
                    context = context,
                    bookLabel = selectedBook ?: "全部台账",
                    entries = scopedEntries.ifEmpty { summary.entries },
                    runningBalances = summary.runningBalanceAfterById,
                    currency = currency,
                )
            },
            onDismiss = { showAnnualExportDialog = false },
        )
    }

    if (showCurrencyPicker) {
        LedgerCurrencyPickerDialog(
            currentCurrency = currency,
            onSelectCurrency = { chosen ->
                onSetCurrency(chosen)
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false },
        )
    }

    if (showBudgetDialog) {
        MonthlyBudgetDialog(
            currentBudgetCents = monthlyBudgetCents,
            onDismiss = { showBudgetDialog = false },
            onConfirm = { cents ->
                onSetMonthlyBudget(cents)
                showBudgetDialog = false
            },
        )
    }

    if (showNewBookDialog) {
        CreateLedgerBookDialog(
            onDismiss = { showNewBookDialog = false },
            onCreate = { book ->
                onAddBook(book)
                selectedBook = book
                showNewBookDialog = false
            },
        )
    }

    editingAccountInit?.let { accName ->
        AccountOpeningBalanceDialog(
            accountName = accName,
            currentInitialCents = initialAccountBalances[accName] ?: 0L,
            onDismiss = { editingAccountInit = null },
            onConfirm = { cents ->
                onSetInitialAccountBalance(accName, cents)
                editingAccountInit = null
            },
        )
    }

    val filteredEntries = remember(summary.entries, filterTypeName, filterCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        summary.entries.filter { entry ->
            val typeOk = when (filterTypeName) {
                LedgerEntryType.EXPENSE.name -> entry.type == LedgerEntryType.EXPENSE
                LedgerEntryType.INCOME.name -> entry.type == LedgerEntryType.INCOME
                LedgerEntryType.TRANSFER.name -> entry.type == LedgerEntryType.TRANSFER
                else -> true
            }
            val catOk = filterCategory == null || entry.category == filterCategory
            val queryOk = q.isEmpty() ||
                entry.category.lowercase().contains(q) ||
                entry.note.lowercase().contains(q) ||
                entry.account.lowercase().contains(q) ||
                entry.targetAccount.lowercase().contains(q) ||
                entry.counterparty.lowercase().contains(q) ||
                entry.projectTag.lowercase().contains(q) ||
                entry.voucherNo.lowercase().contains(q)
            typeOk && catOk && queryOk
        }
    }

    val groupedByDate = remember(filteredEntries) {
        filteredEntries.groupBy { it.date }.toList().sortedByDescending { it.first }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("ledger_screen"),
        contentPadding = PaddingValues(
            start = 18.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            end = 18.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        // 1. Header + Export + Primary Add Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("台账记账", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(
                        text = "多账本 · 账户资产 · 挂账核销 · 导出Excel",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = { showAnnualExportDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("导出/打印", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("ledger_quick_add"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("记一笔", modifier = Modifier.padding(start = 3.dp), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
        }

        // 2. Multi-Book Switcher Strip + Global Currency Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showCurrencyPicker = true }
                            .testTag("ledger_currency_selector"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CurrencyExchange,
                                contentDescription = "选择记账币种",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(13.dp),
                            )
                            androidx.compose.material3.Text(
                                text = "${currency.cleanSymbol} ${currency.code} ▾",
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                item {
                    LedgerChipPill(
                        label = "全部台账",
                        selected = selectedBook == null,
                        onClick = { selectedBook = null },
                    )
                }
                items(availableBooks) { book ->
                    LedgerChipPill(
                        label = book,
                        selected = selectedBook == book,
                        onClick = { selectedBook = book },
                    )
                }
                item {
                    LedgerChipPill(
                        label = "+ 新建台账",
                        selected = false,
                        onClick = { showNewBookDialog = true },
                    )
                }
            }
        }

        // 3. Period Chips + Today Reset
        if (activeTab == LedgerWorkspaceTab.JOURNAL || activeTab == LedgerWorkspaceTab.ANALYTICS) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(LedgerPeriod.entries) { item ->
                            val lang = LocalAppLanguage.current
                            LedgerChipPillRaw(
                                rawLabel = item.localizedLabel(lang),
                                selected = period == item,
                                onClick = {
                                    periodName = item.name
                                    filterCategory = null
                                },
                            )
                        }
                    }
                    if (anchorDate != today) {
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { anchorDateText = today.toString() }) {
                            Text("回到今天", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // 4. Neo-Chinese Vermilion & Warm Gold Dashboard Hero Card
        item {
            LedgerHeroCard(
                periodLabelText = periodLabel(summary.startDate, summary.endDate, period),
                incomeCents = summary.incomeCents,
                expenseCents = summary.expenseCents,
                balanceCents = summary.balanceCents,
                transferCents = summary.transferCents,
                pendingCount = pendingLedger.items.size,
                monthlyExpenseCents = currentMonthSummary.expenseCents,
                monthlyBudgetCents = monthlyBudgetCents,
                showBudget = (period == LedgerPeriod.MONTH || monthlyBudgetCents > 0L) && selectedBook == null,
                onPreviousPeriod = {
                    anchorDateText = LedgerSummaryCalculator.shiftAnchor(anchorDate, period, -1).toString()
                },
                onNextPeriod = {
                    anchorDateText = LedgerSummaryCalculator.shiftAnchor(anchorDate, period, 1).toString()
                },
                onEditBudget = { showBudgetDialog = true },
                onOpenPendingTab = { activeTabName = LedgerWorkspaceTab.RECEIVABLES.name },
            )
        }

        // 5. 4-View Workspace Tabs + Collapsible Search Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    items(LedgerWorkspaceTab.entries) { tab ->
                        val badgeLabel = if (tab == LedgerWorkspaceTab.RECEIVABLES && pendingLedger.items.isNotEmpty()) {
                            "${tab.label} (${pendingLedger.items.size})"
                        } else {
                            tab.label
                        }
                        LedgerTabPill(
                            label = badgeLabel,
                            selected = activeTab == tab,
                            onClick = { activeTabName = tab.name },
                        )
                    }
                }

                if (activeTab == LedgerWorkspaceTab.JOURNAL) {
                    val searchActive = showSearchBar || searchQuery.isNotEmpty()
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (searchActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (searchActive) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (searchActive && searchQuery.isNotEmpty()) {
                                    searchQuery = ""
                                    showSearchBar = false
                                } else {
                                    showSearchBar = !showSearchBar
                                }
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (searchActive && searchQuery.isNotEmpty()) Icons.Outlined.Clear else Icons.Outlined.Search,
                                contentDescription = "搜索分类、备注、账户或往来",
                                tint = if (searchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // 6. Workspace Body by Tab
        when (activeTab) {
            LedgerWorkspaceTab.JOURNAL -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        AnimatedVisibility(visible = showSearchBar || searchQuery.isNotEmpty()) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it.take(30) },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        text = "搜索分类、备注、账户或往来",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(19.dp),
                                    )
                                },
                                trailingIcon = if (searchQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Outlined.Clear, contentDescription = "清除", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                } else null,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                ),
                                singleLine = true,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                item {
                                    LedgerChipPill(
                                        label = "全部",
                                        selected = filterTypeName == "ALL",
                                        onClick = { filterTypeName = "ALL" },
                                    )
                                }
                                items(LedgerEntryType.entries) { t ->
                                    LedgerChipPill(
                                        label = t.displayName,
                                        selected = filterTypeName == t.name,
                                        onClick = { filterTypeName = t.name },
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = "明细 · ${filteredEntries.size}笔",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        if (filterCategory != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.clickable { filterCategory = null },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text("已按分类筛选：${filterCategory.orEmpty()}", color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelMedium)
                                    Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }
                }

                if (groupedByDate.isEmpty()) {
                    item {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("这个时间段还没有账目。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Button(onClick = { showCreateDialog = true }) {
                                    Icon(Icons.Outlined.Add, contentDescription = null)
                                    Text("记第一笔账", modifier = Modifier.padding(start = 6.dp))
                                }
                            }
                        }
                    }
                } else {
                    groupedByDate.forEach { (date, dayEntries) ->
                        item(key = "header_$date") {
                            val dayIn = dayEntries.filter { it.type == LedgerEntryType.INCOME }.sumOf { it.amountCents }
                            val dayOut = dayEntries.filter { it.type == LedgerEntryType.EXPENSE }.sumOf { it.amountCents }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.SIMPLIFIED_CHINESE)),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (dayOut > 0L) {
                                        Text("−${formatCurrencyCents(dayOut)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                    if (dayIn > 0L) {
                                        Text("+${formatCurrencyCents(dayIn)}", style = MaterialTheme.typography.labelMedium, color = JADE_GREEN)
                                    }
                                }
                            }
                        }
                        items(dayEntries, key = { it.id }) { entry ->
                            LedgerEntryRow(
                                entry = entry,
                                showBookBadge = selectedBook == null,
                                runningBalanceAfter = summary.runningBalanceAfterById[entry.id],
                                onClick = { editingEntryId = entry.id },
                                onViewPhoto = { viewingPhotoEntryId = entry.id },
                                onSettle = { onMarkSettled(entry) },
                                onDelete = { onDelete(entry) },
                            )
                        }
                    }
                }
            }

            LedgerWorkspaceTab.ACCOUNTS -> {
                val netAssetCents = accountBalances.sumOf { it.balanceCents }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("账户净资产合计", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                                Text("点击任意账户可校准期初余额", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = (if (netAssetCents < 0) "−" else "") + formatCurrencyCents(kotlin.math.abs(netAssetCents)),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (netAssetCents >= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
                items(accountBalances, key = { it.account }) { accItem ->
                    AccountAssetRow(
                        item = accItem,
                        onEditOpening = { editingAccountInit = accItem.account },
                    )
                }
            }

            LedgerWorkspaceTab.RECEIVABLES -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PendingStatTile("待收款", pendingLedger.receivableCents, JADE_GREEN, Modifier.weight(1f))
                        PendingStatTile("待付款", pendingLedger.payableCents, MaterialTheme.colorScheme.error, Modifier.weight(1f))
                        PendingStatTile("待报销", pendingLedger.reimbursableCents, Color(0xFFB36B00), Modifier.weight(1f))
                    }
                }
                if (pendingLedger.items.isEmpty()) {
                    item {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("当前没有未结清的应收、应付或待报销款项。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("在「记一笔」中选择待收款 / 待付款 / 待报销即可进入挂账管理。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(pendingLedger.items, key = { "pending_${it.id}" }) { entry ->
                        LedgerEntryRow(
                            entry = entry,
                            showBookBadge = selectedBook == null,
                            runningBalanceAfter = null,
                            onClick = { editingEntryId = entry.id },
                            onViewPhoto = { viewingPhotoEntryId = entry.id },
                            onSettle = { onMarkSettled(entry) },
                            onDelete = { onDelete(entry) },
                        )
                    }
                }
            }

            LedgerWorkspaceTab.ANALYTICS -> {
                item {
                    val activeBreakdown = if (chartType == LedgerEntryType.EXPENSE) summary.expenseBreakdown else summary.incomeBreakdown
                    CategoryBreakdownCard(
                        chartType = chartType,
                        onSwitchChartType = {
                            chartTypeName = it.name
                            filterCategory = null
                        },
                        items = activeBreakdown,
                        selectedCategory = filterCategory,
                        onSelectCategory = { cat ->
                            filterCategory = cat
                            activeTabName = LedgerWorkspaceTab.JOURNAL.name
                        },
                    )
                }
                if (summary.counterpartyBreakdown.isNotEmpty()) {
                    item {
                        CounterpartySummaryCard(items = summary.counterpartyBreakdown)
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun LedgerHeroCard(
    periodLabelText: String,
    incomeCents: Long,
    expenseCents: Long,
    balanceCents: Long,
    transferCents: Long,
    pendingCount: Int,
    monthlyExpenseCents: Long,
    monthlyBudgetCents: Long,
    showBudget: Boolean,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onEditBudget: () -> Unit,
    onOpenPendingTab: () -> Unit,
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF7E161C), Color(0xFFA6322B), Color(0xFFB94336)),
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 4.dp,
        color = Color.Transparent,
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onPreviousPeriod, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "上一周期", tint = Color(0xFFFFE6B3))
                }
                Text(
                    text = periodLabelText,
                    color = Color(0xFFFFF4DC),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onNextPeriod, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "下一周期", tint = Color(0xFFFFE6B3))
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("本期结余", color = Color(0xFFFFDDA1), style = MaterialTheme.typography.labelMedium)
                Text(
                    text = (if (balanceCents < 0) "−" else "") + formatCurrencyCents(kotlin.math.abs(balanceCents)),
                    color = Color(0xFFFFFBF2),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeroMetricBox(
                    label = "总收入",
                    amount = "+${formatCurrencyCents(incomeCents)}",
                    accent = Color(0xFFB7F3CE),
                    modifier = Modifier.weight(1f),
                )
                HeroMetricBox(
                    label = "总支出",
                    amount = "−${formatCurrencyCents(expenseCents)}",
                    accent = Color(0xFFFFD5CE),
                    modifier = Modifier.weight(1f),
                )
            }

            if (transferCents > 0L || pendingCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (transferCents > 0L) {
                        Text(
                            text = "账户互转：${formatCurrencyCents(transferCents)}",
                            color = Color(0xFFFFE5B8),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (pendingCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable(onClick = onOpenPendingTab),
                        ) {
                            Text(
                                text = "待核销挂账 ${pendingCount} 笔 ›",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = Color(0xFFFFF3D1),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            if (showBudget) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.13f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onEditBudget),
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("月度支出预算", color = Color(0xFFFFE7B8), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Icon(Icons.Outlined.Edit, contentDescription = null, tint = Color(0xFFFFE7B8), modifier = Modifier.size(13.dp))
                            }
                            if (monthlyBudgetCents <= 0L) {
                                Text("点击设置预算", color = Color(0xFFFFF8E8), style = MaterialTheme.typography.labelMedium)
                            } else {
                                val remain = monthlyBudgetCents - monthlyExpenseCents
                                Text(
                                    text = if (remain >= 0L) "剩余 ${formatCurrencyCents(remain)}" else "超支 ${formatCurrencyCents(-remain)}",
                                    color = if (remain >= 0L) Color(0xFFC8F7DC) else Color(0xFFFFC4BE),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (monthlyBudgetCents > 0L) {
                            val ratio = (monthlyExpenseCents.toFloat() / monthlyBudgetCents.toFloat()).coerceIn(0f, 1f)
                            val barColor = when {
                                monthlyExpenseCents > monthlyBudgetCents -> Color(0xFFFF8A80)
                                ratio >= 0.8f -> Color(0xFFFFD54F)
                                else -> Color(0xFF81C784)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = barColor,
                                trackColor = Color.White.copy(alpha = 0.22f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricBox(
    label: String,
    amount: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.12f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, color = Color(0xFFFFE9C9), style = MaterialTheme.typography.labelSmall)
            Text(
                text = amount,
                color = accent,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PendingStatTile(
    label: String,
    cents: Long,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = formatCurrencyCents(cents),
                color = accent,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AccountAssetRow(
    item: AccountBalanceItem,
    onEditOpening: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditOpening),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.account, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${item.txCount}笔", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = "流入 +${formatCurrencyCents(item.inflowCents)}  ·  流出 −${formatCurrencyCents(item.outflowCents)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (item.initialCents != 0L) {
                    Text(
                        text = "期初：${formatCurrencyCents(item.initialCents)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (item.balanceCents < 0) "−" else "") + formatCurrencyCents(kotlin.math.abs(item.balanceCents)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (item.balanceCents >= 0L) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                )
                Text("调期初 ›", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    chartType: LedgerEntryType,
    onSwitchChartType: (LedgerEntryType) -> Unit,
    items: List<CategoryBreakdownItem>,
    selectedCategory: String?,
    onSelectCategory: (String) -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("分类占比统计", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(LedgerEntryType.EXPENSE, LedgerEntryType.INCOME).forEach { t ->
                        LedgerChipPill(
                            label = t.displayName,
                            selected = chartType == t,
                            onClick = { onSwitchChartType(t) },
                        )
                    }
                }
            }
            if (items.isEmpty()) {
                Text("暂无该类型记录", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            } else {
                items.take(8).forEach { item ->
                    val pct = (item.ratio * 100).toInt().coerceAtLeast(1)
                    val isSelected = selectedCategory == item.category
                    val barColor = if (chartType == LedgerEntryType.EXPENSE) MaterialTheme.colorScheme.primary else JADE_GREEN
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else Color.Transparent,
                            )
                            .clickable { onSelectCategory(item.category) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(ledgerCategorySymbol(item.category), fontSize = 16.sp)
                                Text(item.category, fontWeight = FontWeight.SemiBold)
                                Text("${item.count}笔 · ${pct}%", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(formatCurrencyCents(item.amountCents), fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { item.ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CounterpartySummaryCard(
    items: List<CounterpartyBreakdownItem>,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("往来对象汇总", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            items.take(10).forEach { p ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(p.counterparty, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "共 ${p.txCount} 笔  ·  收 +${formatCurrencyCents(p.incomeCents)}  支 −${formatCurrencyCents(p.expenseCents)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = (if (p.netCents >= 0) "+" else "−") + formatCurrencyCents(kotlin.math.abs(p.netCents)),
                        fontWeight = FontWeight.Bold,
                        color = if (p.netCents >= 0L) JADE_GREEN else MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LedgerEntryRow(
    entry: LedgerEntry,
    showBookBadge: Boolean,
    runningBalanceAfter: Long?,
    onClick: () -> Unit,
    onViewPhoto: () -> Unit = {},
    onSettle: () -> Unit,
    onDelete: () -> Unit,
) {
    val isPending = entry.settleStatus != LedgerSettleStatus.SETTLED
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = when (entry.type) {
                    LedgerEntryType.INCOME -> Color(0xFFDDF3E5)
                    LedgerEntryType.TRANSFER -> Color(0xFFE3ECFA)
                    LedgerEntryType.EXPENSE -> MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(ledgerCategorySymbol(entry.category), fontSize = 18.sp)
                }
            }
            Column(
                modifier = Modifier
                    .padding(start = 11.dp, end = 10.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = entry.category,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    if (showBookBadge && entry.bookName.isNotBlank() && entry.bookName != LedgerEntry.DEFAULT_LEDGER_BOOK) {
                        Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                            TagBadge(entry.bookName, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    if (isPending) {
                        Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                            TagBadge(entry.settleStatus.displayName, Color(0xFFFFF0D4), Color(0xFF9C5700))
                        }
                    }
                    if (entry.localVoucherPhoto.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onViewPhoto),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 1.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = "凭证图",
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                // Account + Counterparty + Time Metadata Line
                val metaParts = buildList {
                    if (entry.timeText.isNotBlank()) add(entry.timeText)
                    if (entry.type == LedgerEntryType.TRANSFER && entry.account.isNotBlank() && entry.targetAccount.isNotBlank()) {
                        add("${entry.account} → ${entry.targetAccount}")
                    } else if (entry.account.isNotBlank()) {
                        add(entry.account)
                    }
                    if (entry.counterparty.isNotBlank()) add("往来：${entry.counterparty}")
                    if (entry.projectTag.isNotBlank()) add("#${entry.projectTag}")
                    if (entry.voucherNo.isNotBlank()) add("单号:${entry.voucherNo}")
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (entry.note.isNotBlank()) {
                    androidx.compose.material3.Text(
                        text = entry.note,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (isPending) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE3F5EA))
                            .clickable(onClick = onSettle)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.CheckCircleOutline, contentDescription = null, tint = JADE_GREEN, modifier = Modifier.size(14.dp))
                        Text("一键核销结清", color = JADE_GREEN, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val prefix = when (entry.type) {
                    LedgerEntryType.INCOME -> "+"
                    LedgerEntryType.EXPENSE -> "−"
                    LedgerEntryType.TRANSFER -> "⇄ "
                }
                val amountColor = when (entry.type) {
                    LedgerEntryType.INCOME -> JADE_GREEN
                    LedgerEntryType.TRANSFER -> Color(0xFF2B5B9E)
                    LedgerEntryType.EXPENSE -> MaterialTheme.colorScheme.error
                }
                Text(
                    text = prefix + formatCurrencyCents(entry.amountCents),
                    color = amountColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    softWrap = false,
                )
                runningBalanceAfter?.let { runBal ->
                    Text(
                        text = "结余 ${(if (runBal < 0) "−" else "")}${formatCurrencyCents(kotlin.math.abs(runBal))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "删除账目",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun LedgerTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun LedgerChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.dp else 0.8.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.5.dp),
        )
    }
}

@Composable
private fun LedgerChipPillRaw(
    rawLabel: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.dp else 0.8.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        androidx.compose.material3.Text(
            text = rawLabel,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.5.dp),
        )
    }
}

@Composable
private fun TagBadge(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MonthlyBudgetDialog(
    currentBudgetCents: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var input by remember(currentBudgetCents) {
        mutableStateOf(
            if (currentBudgetCents > 0L) "%.2f".format(Locale.US, currentBudgetCents / 100.0).trimEnd('0').trimEnd('.') else "",
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("设置月度支出预算", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("留空或设为 0 表示关闭预算提醒。", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10); error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("月预算金额") },
                    prefix = { androidx.compose.material3.Text("${LocalLedgerCurrency.current.cleanSymbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (currentBudgetCents > 0L) {
                        TextButton(onClick = { onConfirm(0L) }) { Text("清除预算") }
                    }
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(
                        onClick = {
                            if (input.isBlank() || input == "0") {
                                onConfirm(0L)
                            } else {
                                val cents = runCatching {
                                    input.toBigDecimal().setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
                                }.getOrNull()
                                if (cents == null || cents < 0L) {
                                    error = "请输入正确的金额。"
                                } else {
                                    onConfirm(cents)
                                }
                            }
                        },
                    ) { Text("保存") }
                }
            }
        }
    }
}

private fun periodLabel(start: LocalDate, end: LocalDate, period: LedgerPeriod): String = when (period) {
    LedgerPeriod.DAY -> start.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))
    LedgerPeriod.WEEK -> "${start.format(DateTimeFormatter.ofPattern("M月d日"))}—${end.format(DateTimeFormatter.ofPattern("M月d日"))}"
    LedgerPeriod.MONTH -> start.format(DateTimeFormatter.ofPattern("yyyy年M月"))
    LedgerPeriod.QUARTER -> "${start.year}年第${(start.monthValue - 1) / 3 + 1}季度"
    LedgerPeriod.YEAR -> "${start.year}年"
}

private val JADE_GREEN = Color(0xFF237A49)
