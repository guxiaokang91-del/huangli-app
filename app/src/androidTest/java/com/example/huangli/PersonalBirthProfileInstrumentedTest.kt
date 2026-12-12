package com.example.huangli

import android.content.ContextWrapper
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.huangli.data.local.PersonalizationRepository
import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.model.*
import com.example.huangli.ui.settings.BirthProfileScreen
import com.example.huangli.ui.theme.HuangliTheme
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 使用单独的测试偏好命名空间，不修改应用的真实个人档案。 */
@RunWith(AndroidJUnit4::class)
class PersonalBirthProfileInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    @Test fun lunarLeapBirthCanBeEnteredAndSaved() {
        var saved: PersonalBirthProfile? = null
        compose.setContent {
            HuangliTheme {
                BirthProfileScreen(null, BaziGender.FEMALE, PaddingValues(), { saved = it }, {})
            }
        }
        compose.onNodeWithTag("birth_calendar_LUNAR").performClick()
        compose.onNodeWithTag("birth_year").performTextInput("2023")
        compose.onNodeWithTag("birth_month").performClick()
        compose.onNodeWithText("闰二月").performClick()
        compose.onNodeWithTag("birth_hour").performScrollTo().performTextInput("23")
        compose.onNodeWithTag("birth_minute").performTextInput("59")
        compose.onNodeWithTag("save_birth_profile").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(LocalDate.of(2023, 3, 22), saved?.solarDate)
            assertEquals(true, saved?.enteredDate?.isLeapMonth)
            assertEquals(BirthCalendarType.LUNAR, saved?.enteredDate?.calendar)
            assertEquals(23, saved?.birthHour)
            assertEquals(59, saved?.birthMinute)
            assertEquals(BaziGender.FEMALE, saved?.gender)
        }
    }

    @Test fun emptyBirthCannotBeSaved() {
        var saved: PersonalBirthProfile? = null
        compose.setContent { HuangliTheme { BirthProfileScreen(null, BaziGender.MALE, PaddingValues(), { saved = it }, {}) } }
        compose.onNodeWithTag("save_birth_profile").performScrollTo().performClick()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithText("请填写出生年份").assertExists()
    }

    @Test fun switchingCalendarPreservesTheBirthInstant() {
        val original = BirthProfileCalendar.create(BirthDateInput(BirthCalendarType.LUNAR, 2023, 2, 1, true), 0, 7, BaziGender.FEMALE)
        var saved: PersonalBirthProfile? = null
        compose.setContent { HuangliTheme { BirthProfileScreen(original, BaziGender.MALE, PaddingValues(), { saved = it }, {}) } }
        compose.onNodeWithTag("birth_calendar_SOLAR").performClick()
        compose.onNodeWithTag("save_birth_profile").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(original.toRequest(), saved?.toRequest())
            assertEquals(BirthCalendarType.SOLAR, saved?.enteredDate?.calendar)
        }
    }

    @Test fun repositoryRestoresPersonalBirthAndKeepsFavoritesSeparate() {
        val context = object : ContextWrapper(InstrumentationRegistry.getInstrumentation().targetContext) {
            override fun getApplicationContext() = this
            override fun getSharedPreferences(name: String, mode: Int) =
                super.getSharedPreferences("birth_profile_instrumented_test_$name", mode)
        }
        val repository = PersonalizationRepository(context)
        val profile = BirthProfileCalendar.create(BirthDateInput(BirthCalendarType.LUNAR, 2023, 2, 1, true), 23, 59, BaziGender.FEMALE)
        val unrelated = BaziRequest(LocalDate.of(1982, 9, 10), 6, 0, BaziGender.MALE)
        repository.setPersonalBirthProfile(profile)
        if (!repository.isFavorite(unrelated)) repository.toggleFavorite(unrelated)
        repository.setActiveBazi(unrelated)
        val restored = PersonalizationRepository(context).state.value
        assertEquals(profile, restored.personalBirthProfile)
        assertEquals(profile.toSavedBazi(restored.displayName), restored.directionWealthBazi)
        assertTrue(restored.savedBazi.any { it.birthDate == unrelated.birthDate.toString() })
        repository.removeFavorite(PersonalizationRepository.favoriteId(unrelated))
        assertEquals(profile, PersonalizationRepository(context).state.value.personalBirthProfile)
    }
}
