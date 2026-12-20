package com.example.huangli.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.huangli.domain.model.*
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class ElectionFavoritesRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("election_favorites", Context.MODE_PRIVATE)
    private val mutableState = MutableStateFlow(load())
    val state = mutableState.asStateFlow()

    fun toggle(saved: SavedElection) {
        val old = mutableState.value
        val updated = if (old.any { it.id == saved.id }) old.filterNot { it.id == saved.id }
        else (listOf(saved) + old).take(50)
        persist(updated)
    }

    fun remove(id: String) {
        val old = mutableState.value
        if (old.none { it.id == id }) return
        persist(old.filterNot { it.id == id })
    }

    fun exportForBackup(): JSONArray = JSONArray().apply {
        mutableState.value.forEach { put(encode(it)) }
    }

    fun restoreFromBackup(array: JSONArray?) {
        if (array == null) return
        val restored = (0 until array.length())
            .mapNotNull { index -> runCatching { decode(array.getJSONObject(index)) }.getOrNull() }
            .take(50)
        persist(restored)
    }

    private fun persist(values: List<SavedElection>) {
        preferences.edit { putString("items", JSONArray().apply { values.forEach { put(encode(it)) } }.toString()) }
        mutableState.value = values
    }

    private fun load(): List<SavedElection> = runCatching {
        val array = JSONArray(preferences.getString("items", "[]"))
        (0 until array.length()).mapNotNull { index -> runCatching { decode(array.getJSONObject(index)) }.getOrNull() }.take(50)
    }.getOrDefault(emptyList())

    private fun encode(saved: SavedElection): JSONObject {
        val slot = saved.slot
        return JSONObject().put("id", saved.id).put("activity", saved.activity.name)
            .put("customTitle", saved.customTitle)
            .put("participants", JSONArray(saved.participants)).put("version", saved.ruleVersion)
            .put("start", slot.start.toString()).put("end", slot.endExclusive.toString())
            .put("solarDate", slot.start.toLocalDate().toString())
            .put("pillars", JSONArray(slot.pillars)).put("lunar", slot.lunarText.ifBlank { NoteBatchGenerator.formatLunarShort(slot.start.toLocalDate()) }).put("deity", slot.deity)
            .put("yellow", slot.yellowPath).put("day", slot.dayVerdict.name).put("hour", slot.hourVerdict.name)
            .put("grade", slot.grade.name).put("personal", JSONArray(slot.personalNotes))
            .put("evidence", JSONArray().apply {
                slot.evidence.forEach { put(JSONObject().put("title", it.title).put("detail", it.detail).put("id", it.ruleId).put("source", it.source)) }
            })
    }

    private fun decode(json: JSONObject): SavedElection {
        val evidence = json.getJSONArray("evidence")
        val slot = ElectionSlot(
            LocalDateTime.parse(json.getString("start")), LocalDateTime.parse(json.getString("end")),
            strings(json.getJSONArray("pillars")), json.getString("lunar"), json.getString("deity"), json.getBoolean("yellow"),
            ElectionVerdict.valueOf(json.getString("day")), ElectionVerdict.valueOf(json.getString("hour")),
            ElectionGrade.valueOf(json.getString("grade")),
            (0 until evidence.length()).map { index ->
                val item = evidence.getJSONObject(index)
                ElectionEvidence(item.getString("title"), item.getString("detail"), item.getString("id"), item.getString("source"))
            }, strings(json.getJSONArray("personal")),
        )
        require(slot.pillars.size == 4 && slot.endExclusive > slot.start)
        val act = runCatching { ElectionActivity.valueOf(json.getString("activity")) }.getOrDefault(ElectionActivity.CUSTOM)
        return SavedElection(
            id = json.getString("id"),
            activity = act,
            participants = strings(json.getJSONArray("participants")),
            slot = slot,
            ruleVersion = json.getString("version"),
            customTitle = json.optString("customTitle", ""),
        )
    }

    private fun strings(array: JSONArray) = (0 until array.length()).map(array::getString)
}
