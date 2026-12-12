package com.example.huangli.data.real

import com.example.huangli.data.local.PersonalBirthProfileCodec
import com.example.huangli.domain.model.*
import com.nlf.calendar.Solar
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class BirthProfileCalendarTest {
    @Test fun springFestivalConvertsBothWays() {
        val input = BirthDateInput(BirthCalendarType.LUNAR, 2024, 1, 1)
        assertEquals(LocalDate.of(2024, 2, 10), BirthProfileCalendar.toSolar(input))
        assertEquals(input, BirthProfileCalendar.fromSolar(LocalDate.of(2024, 2, 10), BirthCalendarType.LUNAR))
    }

    @Test fun leapMonthIsNotAnOrdinaryMonth() {
        val regular = BirthDateInput(BirthCalendarType.LUNAR, 2023, 2, 1)
        val leap = regular.copy(isLeapMonth = true)
        assertEquals(LocalDate.of(2023, 2, 20), BirthProfileCalendar.toSolar(regular))
        assertEquals(LocalDate.of(2023, 3, 22), BirthProfileCalendar.toSolar(leap))
        assertTrue(BirthProfileCalendar.format(leap).contains("闰二月"))
        assertEquals(listOf(1, 2, -2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12), BirthProfileCalendar.months(BirthCalendarType.LUNAR, 2023))
    }

    @Test fun nonexistentLeapMonthsAreRejected() {
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.LUNAR, 2024, 2, 1, true)) }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.LUNAR, 2023, 3, 1, true)) }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.SOLAR, 2023, 2, 1, true)) }
    }

    @Test fun lunarSmallMonthDoesNotAcceptDayThirty() {
        val month = BirthProfileCalendar.months(BirthCalendarType.LUNAR, 2024)
            .first { BirthProfileCalendar.dayCount(BirthCalendarType.LUNAR, 2024, it) == 29 }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.LUNAR, 2024, kotlin.math.abs(month), 30, month < 0)) }
    }

    @Test fun gregorianLeapYearAndInvalidFieldsAreValidated() {
        assertEquals(LocalDate.of(2000, 2, 29), BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.SOLAR, 2000, 2, 29)))
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.SOLAR, 1900, 2, 29)) }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.SOLAR, 2024, 4, 31)) }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.LUNAR, 2024, 0, 1)) }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.LUNAR, 2024, 1, 0)) }
    }

    @Test fun solarRangeEdgesRoundTripIncludingPreviousLunarYear() {
        listOf(BirthProfileCalendar.minSolarDate, BirthProfileCalendar.maxSolarDate).forEach { date ->
            BirthCalendarType.entries.forEach { calendar ->
                assertEquals(date, BirthProfileCalendar.toSolar(BirthProfileCalendar.fromSolar(date, calendar)))
            }
        }
        assertEquals(1899, BirthProfileCalendar.fromSolar(BirthProfileCalendar.minSolarDate, BirthCalendarType.LUNAR).year)
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.LUNAR, 1899, 1, 1)) }
        invalid { BirthProfileCalendar.toSolar(BirthDateInput(BirthCalendarType.SOLAR, 2101, 1, 1)) }
    }

    @Test fun conversionMatchesIndependentCalendarAcrossRange() {
        for (year in 1900..2100) {
            for (month in listOf(1, 3, 7, 12)) {
                val solar = LocalDate.of(year, month, 15)
                val lunar = BirthProfileCalendar.fromSolar(solar, BirthCalendarType.LUNAR)
                val reference = Solar.fromYmd(year, month, 15).lunar
                assertEquals("$solar lunar year", reference.year, lunar.year)
                assertEquals("$solar lunar month", reference.month, if (lunar.isLeapMonth) -lunar.month else lunar.month)
                assertEquals("$solar lunar day", reference.day, lunar.day)
                assertEquals(solar, BirthProfileCalendar.toSolar(lunar))
            }
        }
    }

    @Test fun conversionDoesNotChangeTimeOrApplyZiHourTwice() {
        val lunar = BirthDateInput(BirthCalendarType.LUNAR, 2024, 1, 1)
        val profile = BirthProfileCalendar.create(lunar, 23, 59, BaziGender.FEMALE)
        assertEquals(BaziRequest(LocalDate.of(2024, 2, 10), 23, 59, BaziGender.FEMALE), profile.toRequest())
        val solarProfile = BirthProfileCalendar.create(BirthProfileCalendar.fromSolar(profile.solarDate, BirthCalendarType.SOLAR), 23, 59, BaziGender.FEMALE)
        val calculator = TymeBaziCalculator()
        assertEquals(calculator.calculate(solarProfile.toRequest()).pillars, calculator.calculate(profile.toRequest()).pillars)
    }

    @Test fun invalidTimesCannotBeSaved() {
        val date = BirthDateInput(BirthCalendarType.SOLAR, 1990, 1, 1)
        listOf(-1 to 0, 24 to 0, 12 to -1, 12 to 60).forEach { (hour, minute) ->
            invalid { BirthProfileCalendar.create(date, hour, minute, BaziGender.MALE) }
        }
    }

    @Test fun savedProfileRoundTripKeepsCalendarLeapMonthAndExactTime() {
        val original = BirthProfileCalendar.create(BirthDateInput(BirthCalendarType.LUNAR, 2023, 2, 1, true), 0, 7, BaziGender.FEMALE)
            .copy(marriageStatus = MarriageStatus.MARRIED, marriageYear = 2045)
        assertEquals(original, PersonalBirthProfileCodec.decode(PersonalBirthProfileCodec.encode(original)))
        val solar = BirthProfileCalendar.create(BirthDateInput(BirthCalendarType.SOLAR, 1982, 9, 10), 23, 59, BaziGender.MALE)
        assertEquals(solar, PersonalBirthProfileCodec.decode(PersonalBirthProfileCodec.encode(solar)))
        assertEquals(solar, PersonalBirthProfileCodec.decode("1|SOLAR|1982|9|10|0|23|59|MALE"))
    }

    @Test fun corruptOrMissingProfileDoesNotBecomeInventedBirthData() {
        listOf(null, "", "2|SOLAR|1990|1|1|0|0|0|MALE", "1|SOLAR|2023|2|29|0|0|0|MALE", "1|LUNAR|2024|2|1|1|0|0|MALE", "1|SOLAR|1990|1|1|0|24|0|MALE", "1|SOLAR|1990|1|1|x|0|0|MALE").forEach {
            assertNull(PersonalBirthProfileCodec.decode(it))
        }
    }

    @Test fun viewingOtherChartsDoesNotReplacePersonalReminderProfile() {
        val own = BirthProfileCalendar.create(BirthDateInput(BirthCalendarType.SOLAR, 1990, 1, 1), 6, 15, BaziGender.FEMALE)
        val other = SavedBazi("other", "他人", "2000-01-01", 18, 0, BaziGender.MALE)
        val state = PersonalizationState(personalBirthProfile = own, activeBazi = other, savedBazi = listOf(other))
        assertEquals(own.toSavedBazi(), state.directionWealthBazi)
        assertEquals(own, state.copy(activeBazi = other.copy(birthHour = 8), savedBazi = emptyList()).personalBirthProfile)
        assertEquals(own.toSavedBazi(), state.copy(activeBazi = other.copy(birthHour = 8)).directionWealthBazi)
    }

    @Test fun oldUsersRetainLegacyReminderBindingUntilTheySaveTheirProfile() {
        val old = SavedBazi("old", "原提醒", "1982-09-10", 6, 0, BaziGender.MALE)
        assertNull(PersonalizationState(activeBazi = old).personalBazi)
        assertEquals(old, PersonalizationState(activeBazi = old).directionWealthBazi)
        assertNull(PersonalizationState().directionWealthBazi)
    }

    @Test fun electionIdentityTracksBirthChangesButNotInputCalendar() {
        val lunar = BirthProfileCalendar.create(BirthDateInput(BirthCalendarType.LUNAR, 2023, 2, 1, true), 8, 0, BaziGender.MALE)
        val solar = BirthProfileCalendar.create(BirthProfileCalendar.fromSolar(lunar.solarDate, BirthCalendarType.SOLAR), 8, 0, BaziGender.MALE)
        assertEquals(lunar.toSavedBazi().id, solar.toSavedBazi().id)
        assertNotEquals(lunar.toSavedBazi().id, lunar.copy(birthMinute = 1).toSavedBazi().id)
        assertNotEquals(lunar.toSavedBazi().id, lunar.copy(gender = BaziGender.FEMALE).toSavedBazi().id)
    }

    private fun invalid(block: () -> Unit) {
        assertThrows(IllegalArgumentException::class.java) { block() }
    }
}
