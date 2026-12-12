package com.example.huangli.ui.ledger

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.huangli.domain.model.LedgerAmountParser
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.LedgerSettleStatus
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import java.io.File
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun LedgerEntryDialog(
    initialDate: LocalDate,
    defaultBookName: String,
    availableBooks: List<String>,
    recentCounterparties: List<String>,
    initialEntry: LedgerEntry?,
    onDismiss: () -> Unit,
    onSave: (LedgerEntry) -> Unit,
    onDelete: (() -> Unit)? = null,
    onOpenCurrencyPicker: (() -> Unit)? = null,
) {
    val activeCurrency = LocalLedgerCurrency.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }
    val nowTime = remember { LocalTime.now() }

    var bookName by remember(initialEntry, defaultBookName) {
        mutableStateOf(initialEntry?.bookName?.ifBlank { defaultBookName } ?: defaultBookName)
    }
    var showCustomBookInput by remember { mutableStateOf(false) }

    var date by remember(initialEntry, initialDate) { mutableStateOf(initialEntry?.date ?: initialDate) }
    var timeText by remember(initialEntry) {
        mutableStateOf(
            initialEntry?.timeText?.ifBlank { "%02d:%02d".format(nowTime.hour, nowTime.minute) }
                ?: "%02d:%02d".format(nowTime.hour, nowTime.minute),
        )
    }
    var type by remember(initialEntry) { mutableStateOf(initialEntry?.type ?: LedgerEntryType.EXPENSE) }
    var amountField by remember(initialEntry) {
        val initStr = initialEntry?.let { "%.2f".format(Locale.US, it.amountCents / 100.0).trimEnd('0').trimEnd('.') }.orEmpty()
        mutableStateOf(TextFieldValue(text = initStr, selection = TextRange(initStr.length)))
    }
    val amount = amountField.text
    val amountFocusRequester = remember { FocusRequester() }
    var category by remember(initialEntry) { mutableStateOf(initialEntry?.category ?: "餐饮") }
    var userTouchedCategory by remember { mutableStateOf(initialEntry != null) }
    var account by remember(initialEntry) { mutableStateOf(initialEntry?.account?.ifBlank { "微信" } ?: "微信") }
    var targetAccount by remember(initialEntry) { mutableStateOf(initialEntry?.targetAccount?.ifBlank { "银行卡" } ?: "银行卡") }
    var settleStatus by remember(initialEntry) { mutableStateOf(initialEntry?.settleStatus ?: LedgerSettleStatus.SETTLED) }
    var counterparty by remember(initialEntry) { mutableStateOf(initialEntry?.counterparty.orEmpty()) }
    var projectTag by remember(initialEntry) { mutableStateOf(initialEntry?.projectTag.orEmpty()) }
    var voucherNo by remember(initialEntry) { mutableStateOf(initialEntry?.voucherNo.orEmpty()) }
    var localVoucherPhoto by remember(initialEntry) { mutableStateOf(initialEntry?.localVoucherPhoto.orEmpty()) }
    var note by remember(initialEntry) { mutableStateOf(initialEntry?.note.orEmpty()) }

    // Track newly created local photo files in this dialog session so Cancel cleans up uncommitted files
    val sessionCreatedPhotos = remember { mutableStateListOf<String>() }
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var isScanningReceipt by remember { mutableStateOf(false) }
    var scanFeedback by remember { mutableStateOf<String?>(null) }
    var ocrCandidates by remember { mutableStateOf<List<String>>(emptyList()) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showFullPhotoViewer by remember { mutableStateOf(false) }

    var error by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(localVoucherPhoto) {
        previewBitmap = if (localVoucherPhoto.isNotBlank()) {
            LocalVoucherPhotoStore.loadThumbnailBitmap(context, localVoucherPhoto, maxEdgePx = 480)
        } else {
            null
        }
    }

    fun applyOcrFields(ocr: VoucherOcrResult) {
        val filledLabels = mutableListOf<String>()
        if (!ocr.amountText.isNullOrBlank()) {
            amountField = TextFieldValue(
                text = ocr.amountText,
                selection = TextRange(ocr.amountText.length),
            )
            error = null
            filledLabels += "金额"
        }
        if (!ocr.primaryVoucherNo.isNullOrBlank()) {
            voucherNo = ocr.primaryVoucherNo.take(34)
            filledLabels += "单号"
        }
        ocrCandidates = ocr.candidateVouchers
        if (ocr.date != null && initialEntry == null) {
            date = ocr.date
            filledLabels += "日期"
        }
        if (!ocr.timeText.isNullOrBlank() && initialEntry == null) {
            timeText = ocr.timeText
        }
        if (!ocr.counterparty.isNullOrBlank() && (counterparty.isBlank() || initialEntry == null)) {
            counterparty = ocr.counterparty.take(24)
            filledLabels += "往来商户"
        }
        if (!ocr.suggestedAccount.isNullOrBlank() && initialEntry == null) {
            account = ocr.suggestedAccount
        }
        if (!ocr.suggestedCategory.isNullOrBlank() && !userTouchedCategory && type == LedgerEntryType.EXPENSE && ocr.suggestedCategory in EXPENSE_CATEGORIES) {
            category = ocr.suggestedCategory
            filledLabels += "分类"
        }
        scanFeedback = if (filledLabels.isNotEmpty()) {
            "已自动识别并填入：${filledLabels.joinToString("、")}（照片仅存本机）"
        } else {
            "单据照片已保存至本机，未检测到清晰金额/单号，可手动补充"
        }
    }

    fun processImageUri(uri: Uri, tempFile: File?) {
        isScanningReceipt = true
        scanFeedback = null
        scope.launch {
            val prevUnsavedToDelete = localVoucherPhoto.takeIf { it in sessionCreatedPhotos }.orEmpty()
            val scan = LocalVoucherPhotoStore.saveLocallyAndScan(
                context = context,
                sourceUri = uri,
                tempCaptureFileToDelete = tempFile,
                previousLocalFileToReplace = prevUnsavedToDelete,
            )
            isScanningReceipt = false
            if (scan != null) {
                if (prevUnsavedToDelete.isNotBlank()) {
                    sessionCreatedPhotos.remove(prevUnsavedToDelete)
                }
                sessionCreatedPhotos.add(scan.localFileName)
                localVoucherPhoto = scan.localFileName
                applyOcrFields(scan.ocrResult)
            } else {
                scanFeedback = "单据图片读取失败，请重试"
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val file = pendingCaptureFile
        val uri = pendingCaptureUri
        pendingCaptureFile = null
        pendingCaptureUri = null
        if (success && uri != null) {
            processImageUri(uri, file)
        } else {
            file?.let { runCatching { it.delete() } }
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            processImageUri(uri, null)
        }
    }

    fun launchCameraScan() {
        runCatching {
            val (file, uri) = LocalVoucherPhotoStore.createTempCameraCapture(context)
            pendingCaptureFile = file
            pendingCaptureUri = uri
            takePictureLauncher.launch(uri)
        }.onFailure {
            scanFeedback = "无法启动系统相机，请检查相机是否可用"
        }
    }

    fun handleCancelAndDismiss() {
        val originalPhoto = initialEntry?.localVoucherPhoto.orEmpty()
        sessionCreatedPhotos.forEach { created ->
            if (created != originalPhoto) {
                LocalVoucherPhotoStore.deleteLocalPhoto(context, created)
            }
        }
        onDismiss()
    }

    if (showFullPhotoViewer && localVoucherPhoto.isNotBlank()) {
        VoucherPhotoViewerDialog(
            fileName = localVoucherPhoto,
            voucherNo = voucherNo,
            onDismiss = { showFullPhotoViewer = false },
        )
    }

    val categories = when (type) {
        LedgerEntryType.EXPENSE -> EXPENSE_CATEGORIES
        LedgerEntryType.INCOME -> INCOME_CATEGORIES
        LedgerEntryType.TRANSFER -> TRANSFER_CATEGORIES
    }

    val statusChoices = when (type) {
        LedgerEntryType.EXPENSE -> listOf(
            LedgerSettleStatus.SETTLED,
            LedgerSettleStatus.PAYABLE,
            LedgerSettleStatus.REIMBURSABLE,
        )
        LedgerEntryType.INCOME -> listOf(
            LedgerSettleStatus.SETTLED,
            LedgerSettleStatus.RECEIVABLE,
        )
        LedgerEntryType.TRANSFER -> listOf(LedgerSettleStatus.SETTLED)
    }

    val parsedCentsPreview = remember(amount) { LedgerAmountParser.parseToCents(amount) }
    val hasFormula = remember(amount) { amount.contains('+') || amount.contains('-') || amount.contains('＋') || amount.contains('－') }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        showDatePicker = false
                    },
                ) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val parts = timeText.split(":")
        val initH = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: nowTime.hour
        val initM = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: nowTime.minute
        val tpState = rememberTimePickerState(initialHour = initH, initialMinute = initM, is24Hour = true)
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("选择账目时间", style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
                    TimePicker(tpState)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showTimePicker = false }) { Text("取消") }
                        Button(
                            onClick = {
                                timeText = "%02d:%02d".format(tpState.hour, tpState.minute)
                                showTimePicker = false
                            },
                        ) { Text("确定") }
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = ::handleCancelAndDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (initialEntry == null) "记一笔台账" else "编辑台账流水",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (onDelete != null) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) {
                            Text("删除")
                        }
                    }
                }

                // 0. Smart Camera Receipt OCR & Local Voucher Banner
                SmartReceiptScanCard(
                    isScanning = isScanningReceipt,
                    feedbackText = scanFeedback,
                    localPhotoFileName = localVoucherPhoto,
                    previewBitmap = previewBitmap,
                    onCameraScan = ::launchCameraScan,
                    onPickGallery = {
                        pickPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onRescanCurrent = {
                        if (localVoucherPhoto.isNotBlank() && !isScanningReceipt) {
                            isScanningReceipt = true
                            scope.launch {
                                val res = LocalVoucherPhotoStore.rescanExistingLocalPhoto(context, localVoucherPhoto)
                                isScanningReceipt = false
                                if (res != null) applyOcrFields(res)
                            }
                        }
                    },
                    onViewFullPhoto = { showFullPhotoViewer = true },
                    onRemovePhoto = {
                        if (localVoucherPhoto in sessionCreatedPhotos && localVoucherPhoto != initialEntry?.localVoucherPhoto) {
                            LocalVoucherPhotoStore.deleteLocalPhoto(context, localVoucherPhoto)
                            sessionCreatedPhotos.remove(localVoucherPhoto)
                        }
                        localVoucherPhoto = ""
                        scanFeedback = null
                    },
                )

                // 1. Transaction Type (Expense / Income / Transfer)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LedgerEntryType.entries.forEach { item ->
                        FilterChip(
                            selected = type == item,
                            onClick = {
                                type = item
                                val nextCats = when (item) {
                                    LedgerEntryType.EXPENSE -> EXPENSE_CATEGORIES
                                    LedgerEntryType.INCOME -> INCOME_CATEGORIES
                                    LedgerEntryType.TRANSFER -> TRANSFER_CATEGORIES
                                }
                                if (category !in nextCats) {
                                    category = nextCats.first()
                                }
                                if (settleStatus !in when (item) {
                                        LedgerEntryType.EXPENSE -> listOf(LedgerSettleStatus.SETTLED, LedgerSettleStatus.PAYABLE, LedgerSettleStatus.REIMBURSABLE)
                                        LedgerEntryType.INCOME -> listOf(LedgerSettleStatus.SETTLED, LedgerSettleStatus.RECEIVABLE)
                                        LedgerEntryType.TRANSFER -> listOf(LedgerSettleStatus.SETTLED)
                                    }
                                ) {
                                    settleStatus = LedgerSettleStatus.SETTLED
                                }
                            },
                            label = { Text(item.displayName, maxLines = 1, softWrap = false) },
                        )
                    }
                }

                // 2. Ledger Book Selector
                Text("所属台账", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableBooks) { b ->
                        FilterChip(
                            selected = bookName == b && !showCustomBookInput,
                            onClick = {
                                bookName = b
                                showCustomBookInput = false
                            },
                            label = { Text(b) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = showCustomBookInput,
                            onClick = { showCustomBookInput = !showCustomBookInput },
                            label = { Text("+ 新台账") },
                        )
                    }
                }
                if (showCustomBookInput) {
                    OutlinedTextField(
                        value = bookName,
                        onValueChange = { bookName = it.take(16) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("自定义台账名称") },
                        placeholder = { Text("例如：装修台账、门店二部、礼金簿") },
                        singleLine = true,
                    )
                }

                // 3. Date & Time Quick Row (never wraps vertically)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LedgerQuickPill(
                        selected = date == today,
                        label = "今天",
                        onClick = { date = today },
                    )
                    LedgerQuickPill(
                        selected = date == today.minusDays(1),
                        label = "昨天",
                        onClick = { date = today.minusDays(1) },
                    )
                    LedgerQuickPill(
                        selected = date != today && date != today.minusDays(1),
                        label = date.format(DateTimeFormatter.ofPattern("M月d日")),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                        },
                        onClick = { showDatePicker = true },
                    )
                    LedgerQuickPill(
                        selected = false,
                        label = timeText,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        onClick = { showTimePicker = true },
                    )
                }

                // 4. Amount Input with Formula Support
                OutlinedTextField(
                    value = amountField,
                    onValueChange = { nextVal ->
                        fun isValidAmountChar(ch: Char) =
                            ch.isDigit() || ch == '.' || ch == '+' || ch == '-' || ch == '＋' || ch == '－'
                        val filtered = nextVal.text.filter(::isValidAmountChar).take(28)
                        val nextSelection = if (filtered == nextVal.text) {
                            nextVal.selection
                        } else {
                            val endOffset = nextVal.text
                                .take(nextVal.selection.end.coerceIn(0, nextVal.text.length))
                                .count(::isValidAmountChar)
                                .coerceAtMost(filtered.length)
                            TextRange(endOffset)
                        }
                        amountField = TextFieldValue(text = filtered, selection = nextSelection)
                        error = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(amountFocusRequester)
                        .testTag("ledger_amount_input"),
                    label = { Text("金额", maxLines = 1, softWrap = false) },
                    placeholder = { Text("支持连加算式，如 35+12.5", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    prefix = {
                        if (onOpenCurrencyPicker != null) {
                            Surface(
                                onClick = onOpenCurrencyPicker,
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.padding(end = 6.dp),
                            ) {
                                androidx.compose.material3.Text(
                                    text = "${activeCurrency.cleanSymbol} ▾",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        } else {
                            androidx.compose.material3.Text("${activeCurrency.cleanSymbol} ")
                        }
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    val cur = amountField.text
                                    val nextStr = if (cur.isNotEmpty() && !cur.endsWith("+") && !cur.endsWith("-") && !cur.endsWith("＋") && !cur.endsWith("－")) {
                                        (cur + "+").take(28)
                                    } else {
                                        cur
                                    }
                                    amountField = TextFieldValue(
                                        text = nextStr,
                                        selection = TextRange(nextStr.length),
                                    )
                                    runCatching { amountFocusRequester.requestFocus() }
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text("连加", maxLines = 1, softWrap = false)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true,
                )
                if (hasFormula && parsedCentsPreview != null) {
                    Text(
                        text = "算式合计：${formatCurrencyCents(parsedCentsPreview)}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // 5. Category Chips + Custom Category
                Text(
                    text = if (type == LedgerEntryType.TRANSFER) "转账用途" else "台账科目分类",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    categories.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = {
                                category = item
                                userTouchedCategory = true
                            },
                            label = { Text("${ledgerCategorySymbol(item)} $item") },
                        )
                    }
                }
                OutlinedTextField(
                    value = if (category in categories) "" else category,
                    onValueChange = { next ->
                        category = next.take(14).ifBlank { categories.first() }
                        userTouchedCategory = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("自定义科目分类") },
                    placeholder = { Text("输入新分类可替换上方选中项", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                )

                // 6. Payment Account(s)
                if (type == LedgerEntryType.TRANSFER) {
                    Text("转出账户", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PAYMENT_ACCOUNTS) { acc ->
                            FilterChip(
                                selected = account == acc,
                                onClick = { account = acc },
                                label = { Text(acc) },
                            )
                        }
                    }
                    Text("转入账户", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PAYMENT_ACCOUNTS) { acc ->
                            FilterChip(
                                selected = targetAccount == acc,
                                onClick = { targetAccount = acc },
                                label = { Text(acc) },
                            )
                        }
                    }
                } else {
                    Text("资金账户", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PAYMENT_ACCOUNTS) { acc ->
                            FilterChip(
                                selected = account == acc,
                                onClick = { account = if (account == acc) "" else acc },
                                label = { Text(acc) },
                            )
                        }
                    }
                }

                // 7. Settle / Receivable / Payable / Reimbursement Status
                if (statusChoices.size > 1) {
                    Text("结清 / 挂账状态", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        statusChoices.forEach { st ->
                            FilterChip(
                                selected = settleStatus == st,
                                onClick = { settleStatus = st },
                                label = { Text(st.displayName, maxLines = 1, softWrap = false) },
                            )
                        }
                    }
                }

                // 8. Counterparty (Client / Merchant / Relative) with Quick Recent Chips
                if (type != LedgerEntryType.TRANSFER) {
                    OutlinedTextField(
                        value = counterparty,
                        onValueChange = { counterparty = it.take(24) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("往来对象（客户 / 商家 / 亲友，选填）") },
                        placeholder = { Text("例如：张总、山姆超市、李四婚宴") },
                        singleLine = true,
                    )
                    if (recentCounterparties.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(recentCounterparties.take(6)) { party ->
                                FilterChip(
                                    selected = counterparty == party,
                                    onClick = { counterparty = if (counterparty == party) "" else party },
                                    label = { Text(party) },
                                )
                            }
                        }
                    }
                }

                // 9. Voucher / Receipt Number (Full-width with inline Camera Scan) + Project Tag
                OutlinedTextField(
                    value = voucherNo,
                    onValueChange = { voucherNo = it.take(34) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("单据/凭证号（支持拍照自动识别）") },
                    placeholder = { Text("拍照或选图自动提取发票号/单号") },
                    trailingIcon = {
                        IconButton(
                            onClick = ::launchCameraScan,
                            enabled = !isScanningReceipt,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = "拍照识别单据",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    singleLine = true,
                )

                if (ocrCandidates.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "识别到的候选单号（点击切换）：",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ocrCandidates) { candidate ->
                                val chosen = voucherNo == candidate
                                Surface(
                                    shape = CircleShape,
                                    color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(
                                        width = 0.8.dp,
                                        color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { voucherNo = candidate.take(34) },
                                ) {
                                    Text(
                                        text = candidate,
                                        color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = projectTag,
                    onValueChange = { projectTag = it.take(16) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("项目/事由（选填）") },
                    singleLine = true,
                )

                // 10. Detailed Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("台账摘要备注（可选）") },
                    maxLines = 2,
                )

                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = ::handleCancelAndDismiss) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cents = LedgerAmountParser.parseToCents(amount)
                            when {
                                cents == null || cents <= 0L -> error = "请输入正确的金额。"
                                category.isBlank() -> error = "请填写分类。"
                                type == LedgerEntryType.TRANSFER && (account.isBlank() || targetAccount.isBlank()) ->
                                    error = "请选择转出账户和转入账户。"
                                type == LedgerEntryType.TRANSFER && account == targetAccount ->
                                    error = "转出账户与转入账户不能相同。"
                                else -> {
                                    // Clean up any other intermediate session photos except the final chosen one
                                    sessionCreatedPhotos.forEach { created ->
                                        if (created != localVoucherPhoto && created != initialEntry?.localVoucherPhoto) {
                                            LocalVoucherPhotoStore.deleteLocalPhoto(context, created)
                                        }
                                    }
                                    onSave(
                                        LedgerEntry(
                                            id = initialEntry?.id ?: UUID.randomUUID().toString(),
                                            date = date,
                                            type = type,
                                            amountCents = cents,
                                            category = category.trim(),
                                            note = note.trim(),
                                            account = account.trim(),
                                            targetAccount = if (type == LedgerEntryType.TRANSFER) targetAccount.trim() else "",
                                            bookName = bookName.trim().ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK },
                                            timeText = timeText,
                                            counterparty = counterparty.trim(),
                                            projectTag = projectTag.trim(),
                                            voucherNo = voucherNo.trim(),
                                            localVoucherPhoto = localVoucherPhoto.trim(),
                                            settleStatus = if (type == LedgerEntryType.TRANSFER) LedgerSettleStatus.SETTLED else settleStatus,
                                            createdAtEpochMillis = initialEntry?.createdAtEpochMillis ?: System.currentTimeMillis(),
                                        ),
                                    )
                                }
                            }
                        },
                    ) { Text("保存入账") }
                }
            }
        }
    }
}

@Composable
private fun LedgerQuickPill(
    selected: Boolean,
    label: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun SmartReceiptScanCard(
    isScanning: Boolean,
    feedbackText: String?,
    localPhotoFileName: String,
    previewBitmap: Bitmap?,
    onCameraScan: () -> Unit,
    onPickGallery: () -> Unit,
    onRescanCurrent: () -> Unit,
    onViewFullPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF72241D), Color(0xFF963228), Color(0xFFAC4234)),
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF832A22),
        border = BorderStroke(1.dp, Color(0xFFE5BE86).copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE3B0).copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = Color(0xFFFFE3B0),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.DocumentScanner,
                                contentDescription = null,
                                tint = Color(0xFFFFE3B0),
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = if (isScanning) "正在离线识别单据内容..." else "拍照识单自动填表",
                            color = Color(0xFFFFFBF2),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "自动识别金额、单号与商户 · 照片仅存本机",
                            color = Color(0xFFFFDFAD).copy(alpha = 0.9f),
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = Color(0xFFFFE3B0),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(enabled = !isScanning, onClick = onCameraScan),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFF6B221B),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (localPhotoFileName.isBlank()) "拍照识单" else "重拍单据",
                            color = Color(0xFF6B221B),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, Color(0xFFFFE5B8).copy(alpha = 0.32f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(enabled = !isScanning, onClick = onPickGallery),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = Color(0xFFFFF6E5),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "相册选单",
                            color = Color(0xFFFFF6E5),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            if (localPhotoFileName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.22f),
                    border = BorderStroke(0.8.dp, Color(0xFFFFE5B8).copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clickable(onClick = onViewFullPhoto),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (previewBitmap != null) {
                                Image(
                                    bitmap = previewBitmap.asImageBitmap(),
                                    contentDescription = "查看凭证大图",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(54.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ZoomIn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE3B0),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFFB7F3CE),
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "本地单据原图已保存",
                                    color = Color(0xFFFFF8EC),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "点击缩略图放大查看 · 不上传服务器与备份",
                                color = Color(0xFFFFDFAD).copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        IconButton(
                            onClick = onRescanCurrent,
                            enabled = !isScanning,
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = "重新识别",
                                tint = Color(0xFFFFE3B0),
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        IconButton(
                            onClick = onRemovePhoto,
                            enabled = !isScanning,
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "移除单据图片",
                                tint = Color(0xFFFFC4BE),
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }

            if (!feedbackText.isNullOrBlank()) {
                Text(
                    text = feedbackText,
                    color = Color(0xFFC8F7DC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
internal fun AccountOpeningBalanceDialog(
    accountName: String,
    currentInitialCents: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var input by remember(currentInitialCents) {
        mutableStateOf(
            if (currentInitialCents != 0L) "%.2f".format(Locale.US, currentInitialCents / 100.0).trimEnd('0').trimEnd('.') else "",
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("设置「$accountName」期初余额", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("当前余额 = 期初余额 + 累计已结流入 − 累计已结流出（信用卡欠款可填负数）。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' }.take(14); error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("期初金额") },
                    prefix = { androidx.compose.material3.Text("${LocalLedgerCurrency.current.cleanSymbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (currentInitialCents != 0L) {
                        TextButton(onClick = { onConfirm(0L) }) { Text("清零") }
                    }
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(
                        onClick = {
                            if (input.isBlank() || input == "0") {
                                onConfirm(0L)
                            } else {
                                val parsed = runCatching {
                                    input.toBigDecimal().setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
                                }.getOrNull()
                                if (parsed == null) {
                                    error = "请输入正确的金额。"
                                } else {
                                    onConfirm(parsed)
                                }
                            }
                        },
                    ) { Text("保存") }
                }
            }
        }
    }
}

@Composable
internal fun CreateLedgerBookDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("新建专属台账", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("可按家庭、生意门店、装修工程、婚宴礼簿等独立建账核算。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(16) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("台账名称") },
                    placeholder = { Text("例如：装修台账、网店经营") },
                    singleLine = true,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(
                        enabled = name.isNotBlank(),
                        onClick = { onCreate(name.trim()) },
                    ) { Text("创建") }
                }
            }
        }
    }
}

internal fun ledgerCategorySymbol(category: String): String = when (category.trim()) {
    "餐饮" -> "🍜"
    "买菜" -> "🥬"
    "交通" -> "🚇"
    "购物" -> "🛍️"
    "住房", "居家", "房租物业" -> "🏠"
    "通讯" -> "📱"
    "医疗" -> "💊"
    "学习" -> "📚"
    "娱乐" -> "🎬"
    "人情", "礼金" -> "🧧"
    "数码" -> "💻"
    "进货" -> "📦"
    "工资" -> "💼"
    "奖金" -> "🏆"
    "生意", "货款回款" -> "📈"
    "投资", "理财" -> "🪙"
    "兼职" -> "⚡"
    "报销" -> "🧾"
    "存取提现", "信用卡还款", "零钱充值", "账户互转", "备用金划拨" -> "🔄"
    else -> "📒"
}

internal val LocalLedgerCurrency = compositionLocalOf { LedgerCurrency.CNY }

@Composable
internal fun formatCurrencyCents(cents: Long): String = LocalLedgerCurrency.current.formatCents(cents)

@Composable
internal fun LedgerCurrencyPickerDialog(
    currentCurrency: LedgerCurrency,
    onSelectCurrency: (LedgerCurrency) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            LedgerCurrency.entries
        } else {
            LedgerCurrency.entries.filter { c ->
                c.code.lowercase().contains(q) ||
                    c.cleanSymbol.lowercase().contains(q) ||
                    c.nameZh.lowercase().contains(q) ||
                    c.nameEn.lowercase().contains(q)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(520.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CurrencyExchange,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "选择记账币种",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("关闭")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(20) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索代码、名称或符号（如 USD / 美元 / HK$）", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    filtered.forEach { item ->
                        val selected = item == currentCurrency
                        val displayName = if (lang == ResolvedLanguage.EN) item.nameEn else item.nameZh
                        Surface(
                            onClick = { onSelectCurrency(item) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.width(46.dp),
                                ) {
                                    androidx.compose.material3.Text(
                                        text = item.cleanSymbol,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = displayName,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        androidx.compose.material3.Text(
                                            text = item.code,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                    androidx.compose.material3.Text(
                                        text = item.formatCents(128000L),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal val EXPENSE_CATEGORIES = listOf("餐饮", "买菜", "交通", "购物", "居家", "房租物业", "进货", "通讯", "医疗", "学习", "娱乐", "人情", "数码", "其他")
internal val INCOME_CATEGORIES = listOf("工资", "生意", "货款回款", "奖金", "兼职", "理财", "礼金", "报销", "其他")
internal val TRANSFER_CATEGORIES = listOf("账户互转", "信用卡还款", "存取提现", "零钱充值", "备用金划拨")
internal val PAYMENT_ACCOUNTS = listOf("微信", "支付宝", "银行卡", "现金", "信用卡", "对公账户")
