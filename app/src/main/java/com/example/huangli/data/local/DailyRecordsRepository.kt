package com.example.huangli.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.DailyRecordsState
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.LedgerEntryType
import com.example.huangli.domain.model.LedgerSettleStatus
import com.example.huangli.ui.ledger.LocalVoucherPhotoStore
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

class DailyRecordsRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutableState = MutableStateFlow(load())
    val state: StateFlow<DailyRecordsState> = mutableState

    fun upsertNote(note: CalendarNote) = upsertNotes(listOf(note))

    fun upsertNotes(newNotes: List<CalendarNote>) {
        if (newNotes.isEmpty()) return
        val incomingIds = newNotes.mapTo(hashSetOf()) { it.id }
        update { current ->
            current.copy(
                notes = (newNotes + current.notes.filterNot { it.id in incomingIds }).take(MAX_NOTES),
            )
        }
    }

    fun toggleNoteCompleted(id: String) = update { current ->
        current.copy(
            notes = current.notes.map { note ->
                if (note.id == id) note.copy(isCompleted = !note.isCompleted) else note
            },
        )
    }

    fun deleteNote(id: String) = update { current ->
        current.copy(notes = current.notes.filterNot { it.id == id })
    }

    fun deleteNoteSeries(seriesId: String): List<CalendarNote> {
        if (seriesId.isBlank()) return emptyList()
        val removed = mutableState.value.notes.filter { it.seriesId == seriesId }
        if (removed.isNotEmpty()) {
            update { current ->
                current.copy(notes = current.notes.filterNot { it.seriesId == seriesId })
            }
        }
        return removed
    }

    fun upsertLedgerEntry(entry: LedgerEntry) = update { current ->
        val oldPhoto = current.ledgerEntries.firstOrNull { it.id == entry.id }?.localVoucherPhoto.orEmpty()
        if (oldPhoto.isNotBlank() && oldPhoto != entry.localVoucherPhoto) {
            LocalVoucherPhotoStore.deleteLocalPhoto(appContext, oldPhoto)
        }
        val cleanBook = entry.bookName.trim().ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK }
        val extraBooks = if (cleanBook !in LedgerEntry.PRESET_LEDGER_BOOKS && cleanBook !in current.customLedgerBooks) {
            (current.customLedgerBooks + cleanBook).take(20)
        } else {
            current.customLedgerBooks
        }
        current.copy(
            ledgerEntries = (listOf(entry.copy(bookName = cleanBook)) + current.ledgerEntries.filterNot { it.id == entry.id }).take(MAX_LEDGER_ENTRIES),
            customLedgerBooks = extraBooks,
        )
    }

    fun markLedgerEntrySettled(id: String) = update { current ->
        current.copy(
            ledgerEntries = current.ledgerEntries.map { item ->
                if (item.id == id) item.copy(settleStatus = LedgerSettleStatus.SETTLED) else item
            },
        )
    }

    fun deleteLedgerEntry(id: String) = update { current ->
        val oldPhoto = current.ledgerEntries.firstOrNull { it.id == id }?.localVoucherPhoto.orEmpty()
        if (oldPhoto.isNotBlank()) {
            LocalVoucherPhotoStore.deleteLocalPhoto(appContext, oldPhoto)
        }
        current.copy(ledgerEntries = current.ledgerEntries.filterNot { it.id == id })
    }

    fun setMonthlyBudgetCents(cents: Long) = update { current ->
        current.copy(monthlyBudgetCents = cents.coerceAtLeast(0L))
    }

    fun setLedgerCurrency(currency: LedgerCurrency) = update { current ->
        current.copy(ledgerCurrency = currency)
    }

    fun addCustomLedgerBook(bookName: String) {
        val clean = bookName.trim().take(16)
        if (clean.isBlank() || clean in LedgerEntry.PRESET_LEDGER_BOOKS) return
        update { current ->
            if (clean in current.customLedgerBooks) current
            else current.copy(customLedgerBooks = (current.customLedgerBooks + clean).take(20))
        }
    }

    fun setInitialAccountBalance(account: String, cents: Long) {
        val clean = account.trim()
        if (clean.isBlank()) return
        update { current ->
            val next = current.initialAccountBalances.toMutableMap()
            if (cents == 0L) next.remove(clean) else next[clean] = cents
            current.copy(initialAccountBalances = next)
        }
    }

    fun exportForBackup(): JSONObject = JSONObject()
        .put(KEY_NOTES, encodeNotes(mutableState.value.notes))
        .put(KEY_LEDGER, encodeLedger(mutableState.value.ledgerEntries))
        .put(KEY_MONTHLY_BUDGET, mutableState.value.monthlyBudgetCents)
        .put(KEY_CUSTOM_BOOKS, encodeStringList(mutableState.value.customLedgerBooks))
        .put(KEY_ACCOUNT_INIT, encodeAccountBalances(mutableState.value.initialAccountBalances))
        .put(KEY_LEDGER_CURRENCY, mutableState.value.ledgerCurrency.code)

    fun restoreFromBackup(snapshot: JSONObject) {
        preferences.edit {
            putString(KEY_NOTES, snapshot.optString(KEY_NOTES, "[]"))
            putString(KEY_LEDGER, snapshot.optString(KEY_LEDGER, "[]"))
            if (snapshot.has(KEY_MONTHLY_BUDGET)) {
                putLong(KEY_MONTHLY_BUDGET, snapshot.optLong(KEY_MONTHLY_BUDGET, 0L).coerceAtLeast(0L))
            }
            if (snapshot.has(KEY_CUSTOM_BOOKS)) {
                putString(KEY_CUSTOM_BOOKS, snapshot.optString(KEY_CUSTOM_BOOKS, "[]"))
            }
            if (snapshot.has(KEY_ACCOUNT_INIT)) {
                putString(KEY_ACCOUNT_INIT, snapshot.optString(KEY_ACCOUNT_INIT, "{}"))
            }
            if (snapshot.has(KEY_LEDGER_CURRENCY)) {
                putString(KEY_LEDGER_CURRENCY, LedgerCurrency.fromCode(snapshot.optString(KEY_LEDGER_CURRENCY)).code)
            }
        }
        mutableState.value = load()
    }

    private fun update(transform: (DailyRecordsState) -> DailyRecordsState) {
        val updated = transform(mutableState.value)
        mutableState.value = updated
        val localPhotos = updated.ledgerEntries
            .filter { it.localVoucherPhoto.isNotBlank() }
            .associate { it.id to it.localVoucherPhoto }
        preferences.edit {
            putString(KEY_NOTES, encodeNotes(updated.notes))
            putString(KEY_LEDGER, encodeLedger(updated.ledgerEntries))
            putLong(KEY_MONTHLY_BUDGET, updated.monthlyBudgetCents)
            putString(KEY_CUSTOM_BOOKS, encodeStringList(updated.customLedgerBooks))
            putString(KEY_ACCOUNT_INIT, encodeAccountBalances(updated.initialAccountBalances))
            putString(KEY_LEDGER_CURRENCY, updated.ledgerCurrency.code)
            putString(KEY_LOCAL_VOUCHER_PHOTOS, encodeStringMap(localPhotos))
        }
    }

    private fun load(): DailyRecordsState {
        val localPhotos = runCatching {
            decodeStringMap(preferences.getString(KEY_LOCAL_VOUCHER_PHOTOS, "{}").orEmpty())
        }.getOrDefault(emptyMap())
        val rawLedger = runCatching {
            decodeLedger(preferences.getString(KEY_LEDGER, "[]").orEmpty())
        }.getOrDefault(emptyList())
        return DailyRecordsState(
            notes = runCatching { decodeNotes(preferences.getString(KEY_NOTES, "[]").orEmpty()) }.getOrDefault(emptyList()),
            ledgerEntries = rawLedger.map { entry ->
                val localImg = localPhotos[entry.id].orEmpty()
                if (localImg.isNotBlank()) entry.copy(localVoucherPhoto = localImg) else entry
            },
            monthlyBudgetCents = preferences.getLong(KEY_MONTHLY_BUDGET, 0L).coerceAtLeast(0L),
            customLedgerBooks = runCatching { decodeStringList(preferences.getString(KEY_CUSTOM_BOOKS, "[]").orEmpty()) }.getOrDefault(emptyList()),
            initialAccountBalances = runCatching { decodeAccountBalances(preferences.getString(KEY_ACCOUNT_INIT, "{}").orEmpty()) }.getOrDefault(emptyMap()),
            ledgerCurrency = LedgerCurrency.fromCode(preferences.getString(KEY_LEDGER_CURRENCY, LedgerCurrency.CNY.code)),
        )
    }

    private fun encodeNotes(notes: List<CalendarNote>) = JSONArray().apply {
        notes.forEach { note ->
            put(
                JSONObject()
                    .put("id", note.id)
                    .put("date", note.date.toString())
                    .put("title", note.title)
                    .put("content", note.content)
                    .put("tag", note.tag)
                    .put("reminder", note.reminderAtEpochMillis ?: JSONObject.NULL)
                    .put("completed", note.isCompleted)
                    .put("pinned", note.isPinned)
                    .put("series_id", note.seriesId ?: JSONObject.NULL)
                    .put("repeat_label", note.repeatRuleLabel)
                    .put("created", note.createdAtEpochMillis),
            )
        }
    }.toString()

    private fun decodeNotes(raw: String): List<CalendarNote> = buildList {
        val array = JSONArray(raw)
        repeat(array.length()) { index ->
            val item = array.getJSONObject(index)
            val rawSeries = if (item.isNull("series_id")) null else item.optString("series_id").takeIf { it.isNotBlank() }
            add(
                CalendarNote(
                    id = item.getString("id"),
                    date = LocalDate.parse(item.getString("date")),
                    title = item.getString("title"),
                    content = item.optString("content"),
                    tag = item.optString("tag", "日常"),
                    reminderAtEpochMillis = if (item.isNull("reminder")) null else item.getLong("reminder"),
                    isCompleted = item.optBoolean("completed", false),
                    isPinned = item.optBoolean("pinned", false),
                    seriesId = rawSeries,
                    repeatRuleLabel = item.optString("repeat_label", ""),
                    createdAtEpochMillis = item.optLong("created"),
                ),
            )
        }
    }

    private fun encodeLedger(entries: List<LedgerEntry>) = JSONArray().apply {
        entries.forEach { entry ->
            put(
                JSONObject()
                    .put("id", entry.id)
                    .put("date", entry.date.toString())
                    .put("type", entry.type.name)
                    .put("amount", entry.amountCents)
                    .put("category", entry.category)
                    .put("note", entry.note)
                    .put("account", entry.account)
                    .put("target_account", entry.targetAccount)
                    .put("book", entry.bookName)
                    .put("time", entry.timeText)
                    .put("counterparty", entry.counterparty)
                    .put("project", entry.projectTag)
                    .put("voucher", entry.voucherNo)
                    .put("status", entry.settleStatus.name)
                    .put("created", entry.createdAtEpochMillis),
            )
        }
    }.toString()

    private fun decodeLedger(raw: String): List<LedgerEntry> = buildList {
        val array = JSONArray(raw)
        repeat(array.length()) { index ->
            val item = array.getJSONObject(index)
            val parsedType = runCatching { enumValueOf<LedgerEntryType>(item.getString("type")) }
                .getOrDefault(LedgerEntryType.EXPENSE)
            val parsedStatus = runCatching { enumValueOf<LedgerSettleStatus>(item.optString("status", LedgerSettleStatus.SETTLED.name)) }
                .getOrDefault(LedgerSettleStatus.SETTLED)
            add(
                LedgerEntry(
                    id = item.getString("id"),
                    date = LocalDate.parse(item.getString("date")),
                    type = parsedType,
                    amountCents = item.getLong("amount"),
                    category = item.getString("category"),
                    note = item.optString("note"),
                    account = item.optString("account", ""),
                    targetAccount = item.optString("target_account", ""),
                    bookName = item.optString("book", LedgerEntry.DEFAULT_LEDGER_BOOK).ifBlank { LedgerEntry.DEFAULT_LEDGER_BOOK },
                    timeText = item.optString("time", ""),
                    counterparty = item.optString("counterparty", ""),
                    projectTag = item.optString("project", ""),
                    voucherNo = item.optString("voucher", ""),
                    settleStatus = parsedStatus,
                    createdAtEpochMillis = item.optLong("created"),
                ),
            )
        }
    }

    private fun encodeStringList(items: List<String>): String = JSONArray().apply {
        items.forEach { put(it) }
    }.toString()

    private fun decodeStringList(raw: String): List<String> = buildList {
        val arr = JSONArray(raw)
        repeat(arr.length()) { idx ->
            val s = arr.optString(idx).trim()
            if (s.isNotBlank()) add(s)
        }
    }

    private fun encodeAccountBalances(map: Map<String, Long>): String = JSONObject().apply {
        map.forEach { (k, v) -> put(k, v) }
    }.toString()

    private fun decodeAccountBalances(raw: String): Map<String, Long> = buildMap {
        val obj = JSONObject(raw)
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            put(k, obj.optLong(k, 0L))
        }
    }

    private fun encodeStringMap(map: Map<String, String>): String = JSONObject().apply {
        map.forEach { (k, v) -> if (v.isNotBlank()) put(k, v) }
    }.toString()

    private fun decodeStringMap(raw: String): Map<String, String> = buildMap {
        val obj = JSONObject(raw)
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optString(k, "").trim()
            if (v.isNotBlank()) put(k, v)
        }
    }

    private companion object {
        const val PREFS_NAME = "daily_records_v1"
        const val KEY_NOTES = "calendar_notes"
        const val KEY_LEDGER = "ledger_entries"
        const val KEY_MONTHLY_BUDGET = "monthly_budget_cents"
        const val KEY_CUSTOM_BOOKS = "custom_ledger_books"
        const val KEY_ACCOUNT_INIT = "account_initial_balances"
        const val KEY_LEDGER_CURRENCY = "ledger_currency"
        const val KEY_LOCAL_VOUCHER_PHOTOS = "local_only_voucher_photos"
        const val MAX_NOTES = 3000
        const val MAX_LEDGER_ENTRIES = 20000
    }
}
