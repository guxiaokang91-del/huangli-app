package com.example.huangli.ui.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.NoteRepeatMode
import com.example.huangli.ui.calendar.CalendarNoteEditorDialog
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private enum class NotesFilterTab(val label: String) {
    UPCOMING("近期未完"),
    BY_DATE("按日查看"),
    SERIES("周期系列"),
    COMPLETED("已完成"),
    ALL("全部"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    contentPadding: PaddingValues,
    notes: List<CalendarNote>,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onSaveNotes: (List<CalendarNote>) -> Unit,
    onToggleNoteComplete: (CalendarNote) -> Unit,
    onDeleteNote: (CalendarNote) -> Unit,
    onDeleteNoteSeries: (String) -> Unit,
    autoOpenAddNonce: Int = 0,
    onConsumeAutoOpenAdd: () -> Unit = {},
    focusDateNonce: Int = 0,
    onConsumeFocusDate: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val localZone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(localZone) }

    var activeTabName by rememberSaveable { mutableStateOf(NotesFilterTab.UPCOMING.name) }
    val activeTab = NotesFilterTab.valueOf(activeTabName)

    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var initialRepeatModeName by rememberSaveable { mutableStateOf(NoteRepeatMode.NONE.name) }
    var editingNoteId by rememberSaveable { mutableStateOf<String?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(autoOpenAddNonce) {
        if (autoOpenAddNonce > 0) {
            editingNoteId = null
            initialRepeatModeName = NoteRepeatMode.NONE.name
            showEditor = true
            onConsumeAutoOpenAdd()
        }
    }

    LaunchedEffect(focusDateNonce) {
        if (focusDateNonce > 0) {
            activeTabName = NotesFilterTab.BY_DATE.name
            onConsumeFocusDate()
        }
    }

    val editingNote = remember(notes, editingNoteId) {
        editingNoteId?.let { id -> notes.firstOrNull { it.id == id } }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onSelectDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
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

    if (showEditor || editingNote != null) {
        CalendarNoteEditorDialog(
            date = editingNote?.date ?: if (activeTab == NotesFilterTab.BY_DATE) selectedDate else today,
            initialNote = editingNote,
            defaultRepeatMode = NoteRepeatMode.valueOf(initialRepeatModeName),
            onDismiss = {
                showEditor = false
                editingNoteId = null
            },
            onSaveBatch = { batch ->
                onSaveNotes(batch)
                showEditor = false
                editingNoteId = null
            },
            onDelete = editingNote?.let { target ->
                {
                    onDeleteNote(target)
                    editingNoteId = null
                }
            },
            onDeleteSeries = editingNote?.seriesId?.let { sid ->
                {
                    onDeleteNoteSeries(sid)
                    editingNoteId = null
                }
            },
        )
    }

    val todayPendingCount = remember(notes, today) {
        notes.count { it.date == today && !it.isCompleted }
    }
    val upcomingPendingCount = remember(notes, today) {
        val seenSeries = hashSetOf<String>()
        notes
            .filter { !it.isCompleted && !it.date.isBefore(today) }
            .sortedBy { it.date }
            .count { n -> n.seriesId == null || seenSeries.add(n.seriesId) }
    }
    val seriesGroups = remember(notes) {
        notes.filter { !it.seriesId.isNullOrBlank() }
            .groupBy { it.seriesId.orEmpty() }
            .values
            .map { group -> group.sortedBy { it.date } }
            .sortedBy { it.first().date }
    }

    val availableTags = remember(notes) {
        val base = linkedSetOf("日常", "工作", "重要", "纪念日", "生日", "缴费")
        notes.forEach { if (it.tag.isNotBlank()) base.add(it.tag) }
        base.toList()
    }

    val filteredNotes = remember(notes, activeTab, selectedDate, selectedTag, searchQuery, today) {
        val q = searchQuery.trim().lowercase()
        val tabBase = when (activeTab) {
            NotesFilterTab.UPCOMING -> {
                val seenSeries = hashSetOf<String>()
                notes
                    .filter { !it.isCompleted && !it.date.isBefore(today.minusDays(1)) }
                    .sortedBy { it.date }
                    .filter { n -> n.seriesId == null || seenSeries.add(n.seriesId) }
                    .sortedWith(
                        compareByDescending<CalendarNote> { it.isPinned }
                            .thenBy { it.date }
                            .thenBy { it.reminderAtEpochMillis ?: Long.MAX_VALUE },
                    )
            }
            NotesFilterTab.BY_DATE -> {
                notes
                    .filter { it.date == selectedDate }
                    .sortedWith(
                        compareBy<CalendarNote> { it.isCompleted }
                            .thenByDescending { it.isPinned }
                            .thenBy { it.reminderAtEpochMillis ?: Long.MAX_VALUE },
                    )
            }
            NotesFilterTab.SERIES -> {
                notes
                    .filter { !it.seriesId.isNullOrBlank() }
                    .sortedBy { it.date }
            }
            NotesFilterTab.COMPLETED -> {
                notes
                    .filter { it.isCompleted }
                    .sortedByDescending { it.date }
            }
            NotesFilterTab.ALL -> {
                notes.sortedWith(
                    compareBy<CalendarNote> { it.isCompleted }
                        .thenByDescending { it.isPinned }
                        .thenBy { it.date },
                )
            }
        }
        tabBase.filter { note ->
            val tagOk = selectedTag == null || note.tag == selectedTag
            val queryOk = q.isEmpty() ||
                note.title.lowercase().contains(q) ||
                note.content.lowercase().contains(q) ||
                note.tag.lowercase().contains(q) ||
                note.repeatRuleLabel.lowercase().contains(q)
            tagOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("notes_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Neo-Chinese Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "日程记事",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (LocalAppLanguage.current != ResolvedLanguage.EN) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            ) {
                                Text(
                                    text = "岁时笺",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = "待办提醒 · 纪念日 · 周期事项",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = {
                        editingNoteId = null
                        initialRepeatModeName = NoteRepeatMode.NONE.name
                        showEditor = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                    modifier = Modifier.testTag("notes_quick_add"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = "新建记事",
                        modifier = Modifier.padding(start = 4.dp),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // 2. Integrated Neo-Chinese Almanac Scroll Hero Card + Recurring Batch Strip
        item {
            NotesHeroCard(
                todayPending = todayPendingCount,
                upcomingPending = upcomingPendingCount,
                seriesCount = seriesGroups.size,
                activeTab = activeTab,
                isTodaySelected = selectedDate == today,
                onClickToday = {
                    onSelectDate(today)
                    activeTabName = NotesFilterTab.BY_DATE.name
                },
                onClickUpcoming = {
                    activeTabName = NotesFilterTab.UPCOMING.name
                },
                onClickSeries = {
                    activeTabName = NotesFilterTab.SERIES.name
                },
                onQuickBatchMonthly = {
                    editingNoteId = null
                    initialRepeatModeName = NoteRepeatMode.MONTHLY.name
                    showEditor = true
                },
            )
        }

        // 3. Unified Neo-Chinese Segmented Tabs + Search Toggle + Tag Filter Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        items(NotesFilterTab.entries) { tab ->
                            NeoTabPill(
                                label = tab.label,
                                selected = activeTab == tab,
                                onClick = { activeTabName = tab.name },
                            )
                        }
                    }

                    if (activeTab != NotesFilterTab.SERIES && notes.isNotEmpty()) {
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
                                    contentDescription = "搜索记事标题、标签或内容",
                                    tint = if (searchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = (showSearchBar || searchQuery.isNotEmpty()) &&
                        activeTab != NotesFilterTab.SERIES &&
                        notes.isNotEmpty(),
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it.take(30) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("搜索记事标题、标签或内容", style = MaterialTheme.typography.bodyMedium) },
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

                if (activeTab != NotesFilterTab.SERIES && notes.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            NeoTagChip(
                                label = "全部",
                                selected = selectedTag == null,
                                onClick = { selectedTag = null },
                            )
                        }
                        items(availableTags) { t ->
                            NeoTagChip(
                                label = "#$t",
                                selected = selectedTag == t,
                                onClick = { selectedTag = if (selectedTag == t) null else t },
                            )
                        }
                    }
                }
            }
        }

        // 4. Date Selector Bar when in BY_DATE mode
        if (activeTab == NotesFilterTab.BY_DATE) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = { onSelectDate(selectedDate.minusDays(1)) }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "前一天")
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = selectedDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.SIMPLIFIED_CHINESE)),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedDate != today) {
                                TextButton(onClick = { onSelectDate(today) }) {
                                    Text("今天", fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(onClick = { onSelectDate(selectedDate.plusDays(1)) }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "后一天")
                            }
                        }
                    }
                }
            }
        }

        // 5. Content Body
        if (activeTab == NotesFilterTab.SERIES) {
            if (seriesGroups.isEmpty()) {
                item {
                    EmptyNotesCard(
                        message = "还没有设置周期批量记事（如每月固定日还款、交水电或每周例会）。",
                        buttonLabel = "批量设置每月固定事项",
                        onAction = {
                            editingNoteId = null
                            initialRepeatModeName = NoteRepeatMode.MONTHLY.name
                            showEditor = true
                        },
                    )
                }
            } else {
                items(seriesGroups, key = { it.first().seriesId.orEmpty() }) { group ->
                    SeriesGroupCard(
                        group = group,
                        today = today,
                        onEditNext = { id -> editingNoteId = id },
                        onDeleteSeries = { sid -> onDeleteNoteSeries(sid) },
                    )
                }
            }
        } else if (filteredNotes.isEmpty()) {
            item {
                val emptyText = when {
                    searchQuery.isNotBlank() || selectedTag != null -> "未找到匹配的记事。"
                    activeTab == NotesFilterTab.BY_DATE -> "所选日期还没有记事安排。"
                    activeTab == NotesFilterTab.COMPLETED -> "还没有已完成的记事。"
                    else -> "近期没有待完成的记事安排。"
                }
                EmptyNotesCard(
                    message = emptyText,
                    buttonLabel = "添加记事",
                    onAction = {
                        editingNoteId = null
                        initialRepeatModeName = NoteRepeatMode.NONE.name
                        showEditor = true
                    },
                )
            }
        } else {
            items(filteredNotes, key = { it.id }) { note ->
                StandaloneNoteRow(
                    note = note,
                    today = today,
                    localZone = localZone,
                    showDate = activeTab != NotesFilterTab.BY_DATE,
                    onClick = { editingNoteId = note.id },
                    onToggleComplete = { onToggleNoteComplete(note) },
                    onDelete = { onDeleteNote(note) },
                )
            }
        }
    }
}

@Composable
private fun NotesHeroCard(
    todayPending: Int,
    upcomingPending: Int,
    seriesCount: Int,
    activeTab: NotesFilterTab,
    isTodaySelected: Boolean,
    onClickToday: () -> Unit,
    onClickUpcoming: () -> Unit,
    onClickSeries: () -> Unit,
    onQuickBatchMonthly: () -> Unit,
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF72241D), Color(0xFF963228), Color(0xFFAD4335)),
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE5BE86).copy(alpha = 0.42f)),
        color = Color(0xFF832A22),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient),
        ) {
            // Subtle decorative traditional watermark ring in top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-22).dp)
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE5B8).copy(alpha = 0.07f)),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                // Top Row: 3 Interactive Stat Columns separated by delicate gold hairlines
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeroStatColumn(
                        label = "今日待办",
                        value = todayPending.toString(),
                        highlighted = activeTab == NotesFilterTab.BY_DATE && isTodaySelected,
                        onClick = onClickToday,
                        modifier = Modifier.weight(1f),
                    )
                    HeroVerticalDivider()
                    HeroStatColumn(
                        label = "近期未完",
                        value = upcomingPending.toString(),
                        highlighted = activeTab == NotesFilterTab.UPCOMING,
                        onClick = onClickUpcoming,
                        modifier = Modifier.weight(1f),
                    )
                    HeroVerticalDivider()
                    HeroStatColumn(
                        label = "周期系列",
                        value = seriesCount.toString(),
                        highlighted = activeTab == NotesFilterTab.SERIES,
                        onClick = onClickSeries,
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = Color(0xFFFFE5B8).copy(alpha = 0.16f),
                )

                // Bottom Row: Harmonious Single-Line Recurring Batch Setup Bar
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = Color.Black.copy(alpha = 0.15f),
                    border = BorderStroke(0.8.dp, Color(0xFFFFE5B8).copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .clickable(onClick = onQuickBatchMonthly),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFE4B5).copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventRepeat,
                                contentDescription = null,
                                tint = Color(0xFFFFE5B4),
                                modifier = Modifier.size(16.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = "每月固定日 · 周期事项",
                                color = Color(0xFFFFF8EC),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "房贷水电、例会纪念日一键批量生成",
                                color = Color(0xFFFFDFAD).copy(alpha = 0.86f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFE3B0),
                        ) {
                            Text(
                                text = "批量设置 ›",
                                color = Color(0xFF6B221B),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroVerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(Color(0xFFFFE5B8).copy(alpha = 0.22f)),
    )
}

@Composable
private fun HeroStatColumn(
    label: String,
    value: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            color = Color(0xFFFFFBF2),
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        Text(
            text = label,
            color = if (highlighted) Color(0xFFFFF6E5) else Color(0xFFFFE5B8),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NeoTabPill(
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
private fun NeoTagChip(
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
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeriesGroupCard(
    group: List<CalendarNote>,
    today: LocalDate,
    onEditNext: (String) -> Unit,
    onDeleteSeries: (String) -> Unit,
) {
    val sample = group.first()
    val pendingInSeries = group.filter { !it.isCompleted }
    val nextDue = pendingInSeries.firstOrNull { !it.date.isBefore(today) } ?: pendingInSeries.firstOrNull()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.secondary),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "↻ ${sample.repeatRuleLabel.ifBlank { "批量系列" }}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "#${sample.tag}",
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                        androidx.compose.material3.Text(
                            text = sample.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    TextButton(
                        onClick = { sample.seriesId?.let(onDeleteSeries) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text("删整组", fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    text = "共 ${group.size} 期 · 待完成 ${pendingInSeries.size} 期",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                nextDue?.let { next ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditNext(next.id) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("下一期：${next.date}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                            Text("点击编辑 ›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNotesCard(
    message: String,
    buttonLabel: String,
    onAction: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.5.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.EventNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(buttonLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StandaloneNoteRow(
    note: CalendarNote,
    today: LocalDate,
    localZone: ZoneId,
    showDate: Boolean,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
) {
    val isPinnedActive = note.isPinned && !note.isCompleted
    val isDueTodayOrOverdue = !note.isCompleted && !note.date.isAfter(today)

    // 100% opaque surface color (via lerp, NEVER alpha < 1f) so elevation shadows never bleed through
    val cardBgColor = when {
        note.isCompleted -> MaterialTheme.colorScheme.surfaceContainerLow
        isPinnedActive -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.26f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        isPinnedActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val accentBarColor = when {
        note.isCompleted -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
        isPinnedActive || isDueTodayOrOverdue -> MaterialTheme.colorScheme.primary
        !note.seriesId.isNullOrBlank() -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (note.isCompleted) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Crisp 4.dp Neo-Chinese vertical color accent bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentBarColor),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Custom crisp circular completion checkbox
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleComplete),
                    contentAlignment = Alignment.Center,
                ) {
                    if (note.isCompleted) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "标记未完成",
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(21.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.8.dp,
                                    color = if (isPinnedActive || isDueTodayOrOverdue) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    shape = CircleShape,
                                ),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(start = 8.dp, end = 4.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    // Title + Clean Rectangular Seal Pin Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isPinnedActive) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "置顶",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 1.5.dp),
                                )
                            }
                        }
                        androidx.compose.material3.Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (note.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (note.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Structured Micro-Badges Row
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "#${note.tag}",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp),
                            )
                        }

                        if (note.repeatRuleLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = "↻ ${note.repeatRuleLabel}",
                                    color = MaterialTheme.colorScheme.secondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp),
                                )
                            }
                        }

                        if (showDate) {
                            val delta = ChronoUnit.DAYS.between(today, note.date)
                            val countdown = when {
                                delta == 0L -> "今天"
                                delta == 1L -> "明天"
                                delta == -1L -> "昨天"
                                delta in 2..90 -> "${delta}天后"
                                else -> note.date.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                            }
                            val highlightToday = delta == 0L && !note.isCompleted
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (highlightToday) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                            ) {
                                Text(
                                    text = "${note.date.format(DateTimeFormatter.ofPattern("M月d日"))} · $countdown",
                                    color = if (highlightToday) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (highlightToday) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp),
                                )
                            }
                        }

                        note.reminderAtEpochMillis?.let { epoch ->
                            val time = Instant.ofEpochMilli(epoch).atZone(localZone).toLocalTime()
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = "提醒 ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    if (note.content.isNotBlank()) {
                        androidx.compose.material3.Text(
                            text = note.content,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp),
                        )
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "删除记事",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}
