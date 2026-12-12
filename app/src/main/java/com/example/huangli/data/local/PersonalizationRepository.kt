package com.example.huangli.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.huangli.domain.model.AppLanguage
import com.example.huangli.domain.model.AppThemeMode
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.PersonalizationState
import com.example.huangli.domain.model.PersonalBirthProfile
import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.domain.model.WidgetVisualTheme
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

class PersonalizationRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutableState = MutableStateFlow(load())
    val state: StateFlow<PersonalizationState> = mutableState

    fun setDisplayName(value: String) = update { it.copy(displayName = value.trim().take(20)) }
    fun setDefaultGender(value: BaziGender) = update { it.copy(defaultGender = value) }
    fun setOccupation(value: String) = update { it.copy(occupation = value.trim().take(64)) }
    fun setHobbies(values: List<String>) = update {
        it.copy(hobbies = values.map { h -> h.trim() }.filter { h -> h.isNotBlank() }.distinct().take(5))
    }
    fun setLanguage(value: AppLanguage) = update { it.copy(language = value) }
    fun setThemeMode(value: AppThemeMode) = update { it.copy(themeMode = value) }
    fun setLargeText(value: Boolean) = update { it.copy(largeText = value) }
    fun setWidgetTheme(value: WidgetVisualTheme) = update { it.copy(widgetTheme = value) }

    fun setPersonalBirthProfile(value: PersonalBirthProfile) {
        val validated = BirthProfileCalendar.create(value.enteredDate, value.birthHour, value.birthMinute, value.gender).copy(
            marriageStatus = value.marriageStatus,
            marriageYear = value.marriageYear,
        )
        update { it.copy(personalBirthProfile = validated, defaultGender = validated.gender) }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) = update {
        it.copy(
            dailyReminderEnabled = enabled,
            reminderHour = hour.coerceIn(0, 23),
            reminderMinute = minute.coerceIn(0, 59),
        )
    }

    fun setDirectionWealthReminder(enabled: Boolean, hour: Int, minute: Int) = update {
        it.copy(
            directionWealthReminderEnabled = enabled && it.directionWealthBazi != null,
            directionWealthReminderHour = hour.coerceIn(0, 23),
            directionWealthReminderMinute = minute.coerceIn(0, 59),
        )
    }

    fun setActiveBazi(request: BaziRequest) = update { current ->
        current.copy(
            activeBazi = SavedBazi(
                id = favoriteId(request),
                label = current.displayName.ifBlank { "最近排盘" },
                birthDate = request.birthDate.toString(),
                birthHour = request.birthHour,
                birthMinute = request.birthMinute,
                gender = request.gender,
            ),
        )
    }

    fun toggleFavorite(request: BaziRequest) = update { current ->
        val id = favoriteId(request)
        val existing = current.savedBazi.any { it.id == id }
        val favorites = if (existing) {
            current.savedBazi.filterNot { it.id == id }
        } else {
            val label = current.displayName.ifBlank {
                "${request.birthDate} ${"%02d:%02d".format(request.birthHour, request.birthMinute)}"
            }
            listOf(
                SavedBazi(
                    id = id,
                    label = label,
                    birthDate = request.birthDate.toString(),
                    birthHour = request.birthHour,
                    birthMinute = request.birthMinute,
                    gender = request.gender,
                ),
            ) + current.savedBazi
        }
        current.copy(savedBazi = favorites.take(MAX_FAVORITES))
    }

    fun removeFavorite(id: String) = update { current ->
        current.copy(savedBazi = current.savedBazi.filterNot { it.id == id })
    }

    fun isFavorite(request: BaziRequest): Boolean =
        mutableState.value.savedBazi.any { it.id == favoriteId(request) }

    fun exportForBackup(): JSONObject = JSONObject()
        .put(KEY_NAME, mutableState.value.displayName)
        .put(KEY_GENDER, mutableState.value.defaultGender.name)
        .put(KEY_OCCUPATION, mutableState.value.occupation)
        .put(KEY_HOBBIES, mutableState.value.hobbies.joinToString("、"))
        .put(KEY_LANGUAGE, mutableState.value.language.name)
        .put(KEY_THEME, mutableState.value.themeMode.name)
        .put(KEY_LARGE_TEXT, mutableState.value.largeText)
        .put(KEY_REMINDER, mutableState.value.dailyReminderEnabled)
        .put(KEY_REMINDER_HOUR, mutableState.value.reminderHour)
        .put(KEY_REMINDER_MINUTE, mutableState.value.reminderMinute)
        .put(KEY_DIRECTION_REMINDER, mutableState.value.directionWealthReminderEnabled)
        .put(KEY_DIRECTION_REMINDER_HOUR, mutableState.value.directionWealthReminderHour)
        .put(KEY_DIRECTION_REMINDER_MINUTE, mutableState.value.directionWealthReminderMinute)
        .put(KEY_ACTIVE_BAZI, mutableState.value.activeBazi?.let(::encodeSavedBazi) ?: JSONObject.NULL)
        .put(KEY_FAVORITES, encodeFavorites(mutableState.value.savedBazi))
        .put(KEY_BIRTH_PROFILE, mutableState.value.personalBirthProfile?.let(PersonalBirthProfileCodec::encode) ?: JSONObject.NULL)

    fun restoreFromBackup(snapshot: JSONObject) {
        preferences.edit {
            putString(KEY_NAME, snapshot.optString(KEY_NAME, ""))
            putString(KEY_GENDER, snapshot.optString(KEY_GENDER, BaziGender.MALE.name))
            putString(KEY_OCCUPATION, snapshot.optString(KEY_OCCUPATION, ""))
            putString(KEY_HOBBIES, snapshot.optString(KEY_HOBBIES, ""))
            putString(KEY_LANGUAGE, snapshot.optString(KEY_LANGUAGE, AppLanguage.SYSTEM.name))
            putString(KEY_THEME, snapshot.optString(KEY_THEME, AppThemeMode.SYSTEM.name))
            putBoolean(KEY_LARGE_TEXT, snapshot.optBoolean(KEY_LARGE_TEXT, false))
            putBoolean(KEY_REMINDER, snapshot.optBoolean(KEY_REMINDER, false))
            putInt(KEY_REMINDER_HOUR, snapshot.optInt(KEY_REMINDER_HOUR, 8).coerceIn(0, 23))
            putInt(KEY_REMINDER_MINUTE, snapshot.optInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59))
            putBoolean(KEY_DIRECTION_REMINDER, snapshot.optBoolean(KEY_DIRECTION_REMINDER, false))
            putInt(KEY_DIRECTION_REMINDER_HOUR, snapshot.optInt(KEY_DIRECTION_REMINDER_HOUR, 8).coerceIn(0, 23))
            putInt(KEY_DIRECTION_REMINDER_MINUTE, snapshot.optInt(KEY_DIRECTION_REMINDER_MINUTE, 0).coerceIn(0, 59))
            snapshot.optString(KEY_ACTIVE_BAZI).takeIf { it.isNotBlank() }?.let { putString(KEY_ACTIVE_BAZI, it) }
                ?: remove(KEY_ACTIVE_BAZI)
            putString(KEY_FAVORITES, snapshot.optString(KEY_FAVORITES, "[]"))
            snapshot.optString(KEY_BIRTH_PROFILE).takeIf { it.isNotBlank() }?.let { putString(KEY_BIRTH_PROFILE, it) }
                ?: remove(KEY_BIRTH_PROFILE)
        }
        mutableState.value = load()
    }

    private fun update(transform: (PersonalizationState) -> PersonalizationState) {
        val updated = transform(mutableState.value)
        mutableState.value = updated
        persist(updated)
    }

    private fun load(): PersonalizationState = runCatching {
        PersonalizationState(
            displayName = preferences.getString(KEY_NAME, "").orEmpty(),
            defaultGender = enumValueOf(preferences.getString(KEY_GENDER, BaziGender.MALE.name)!!),
            occupation = preferences.getString(KEY_OCCUPATION, "").orEmpty(),
            hobbies = preferences.getString(KEY_HOBBIES, "").orEmpty()
                .split("、", ",", "，", "|")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(5),
            language = runCatching { enumValueOf<AppLanguage>(preferences.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.name)!!) }.getOrDefault(AppLanguage.SYSTEM),
            themeMode = enumValueOf(preferences.getString(KEY_THEME, AppThemeMode.SYSTEM.name)!!),
            largeText = preferences.getBoolean(KEY_LARGE_TEXT, false),
            dailyReminderEnabled = preferences.getBoolean(KEY_REMINDER, false),
            reminderHour = preferences.getInt(KEY_REMINDER_HOUR, 8),
            reminderMinute = preferences.getInt(KEY_REMINDER_MINUTE, 0),
            directionWealthReminderEnabled = preferences.getBoolean(KEY_DIRECTION_REMINDER, false),
            directionWealthReminderHour = preferences.getInt(KEY_DIRECTION_REMINDER_HOUR, 8),
            directionWealthReminderMinute = preferences.getInt(KEY_DIRECTION_REMINDER_MINUTE, 0),
            activeBazi = runCatching { decodeSavedBazi(preferences.getString(KEY_ACTIVE_BAZI, null)) }.getOrNull(),
            savedBazi = runCatching { decodeFavorites(preferences.getString(KEY_FAVORITES, "[]").orEmpty()) }.getOrDefault(emptyList()),
            personalBirthProfile = PersonalBirthProfileCodec.decode(preferences.getString(KEY_BIRTH_PROFILE, null)),
            widgetTheme = runCatching {
                enumValueOf<WidgetVisualTheme>(preferences.getString(KEY_WIDGET_THEME, WidgetVisualTheme.VERMILION_GOLD.name)!!)
            }.getOrDefault(WidgetVisualTheme.VERMILION_GOLD),
        )
    }.getOrDefault(PersonalizationState())

    private fun persist(value: PersonalizationState) {
        preferences.edit {
            putString(KEY_NAME, value.displayName)
            putString(KEY_GENDER, value.defaultGender.name)
            putString(KEY_OCCUPATION, value.occupation)
            putString(KEY_HOBBIES, value.hobbies.joinToString("、"))
            putString(KEY_LANGUAGE, value.language.name)
            putString(KEY_THEME, value.themeMode.name)
            putBoolean(KEY_LARGE_TEXT, value.largeText)
            putBoolean(KEY_REMINDER, value.dailyReminderEnabled)
            putInt(KEY_REMINDER_HOUR, value.reminderHour)
            putInt(KEY_REMINDER_MINUTE, value.reminderMinute)
            putBoolean(KEY_DIRECTION_REMINDER, value.directionWealthReminderEnabled)
            putInt(KEY_DIRECTION_REMINDER_HOUR, value.directionWealthReminderHour)
            putInt(KEY_DIRECTION_REMINDER_MINUTE, value.directionWealthReminderMinute)
            putString(KEY_ACTIVE_BAZI, value.activeBazi?.let(::encodeSavedBazi))
            putString(KEY_FAVORITES, encodeFavorites(value.savedBazi))
            putString(KEY_BIRTH_PROFILE, value.personalBirthProfile?.let(PersonalBirthProfileCodec::encode))
            putString(KEY_WIDGET_THEME, value.widgetTheme.name)
        }
    }

    private fun encodeSavedBazi(saved: SavedBazi) = JSONObject()
        .put("id", saved.id)
        .put("label", saved.label)
        .put("date", saved.birthDate)
        .put("hour", saved.birthHour)
        .put("minute", saved.birthMinute)
        .put("gender", saved.gender.name)
        .toString()

    private fun decodeSavedBazi(raw: String?): SavedBazi? = raw?.let {
        val item = JSONObject(it)
        val date = item.getString("date")
        LocalDate.parse(date)
        SavedBazi(
            id = item.getString("id"),
            label = item.getString("label"),
            birthDate = date,
            birthHour = item.getInt("hour"),
            birthMinute = item.getInt("minute"),
            gender = enumValueOf(item.getString("gender")),
        )
    }

    private fun encodeFavorites(values: List<SavedBazi>) = JSONArray().apply {
        values.forEach { saved ->
            put(
                JSONObject()
                    .put("id", saved.id)
                    .put("label", saved.label)
                    .put("date", saved.birthDate)
                    .put("hour", saved.birthHour)
                    .put("minute", saved.birthMinute)
                    .put("gender", saved.gender.name),
            )
        }
    }.toString()

    private fun decodeFavorites(raw: String): List<SavedBazi> = buildList {
        val array = JSONArray(raw)
        repeat(array.length()) { index ->
            val item = array.getJSONObject(index)
            val date = item.getString("date")
            LocalDate.parse(date)
            add(
                SavedBazi(
                    id = item.getString("id"),
                    label = item.getString("label"),
                    birthDate = date,
                    birthHour = item.getInt("hour"),
                    birthMinute = item.getInt("minute"),
                    gender = enumValueOf(item.getString("gender")),
                ),
            )
        }
    }

    companion object {
        fun favoriteId(request: BaziRequest): String =
            "${request.birthDate}|${request.birthHour}|${request.birthMinute}|${request.gender.name}"

        private const val PREFS_NAME = "personalization"
        private const val KEY_NAME = "name"
        private const val KEY_GENDER = "gender"
        private const val KEY_OCCUPATION = "occupation_v1"
        private const val KEY_HOBBIES = "hobbies_v1"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme"
        private const val KEY_LARGE_TEXT = "large_text"
        private const val KEY_REMINDER = "daily_reminder"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_DIRECTION_REMINDER = "direction_wealth_reminder"
        private const val KEY_DIRECTION_REMINDER_HOUR = "direction_wealth_reminder_hour"
        private const val KEY_DIRECTION_REMINDER_MINUTE = "direction_wealth_reminder_minute"
        private const val KEY_ACTIVE_BAZI = "active_bazi"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_BIRTH_PROFILE = "personal_birth_profile_v1"
        private const val KEY_WIDGET_THEME = "widget_visual_theme_v1"
        private const val MAX_FAVORITES = 30
    }
}
