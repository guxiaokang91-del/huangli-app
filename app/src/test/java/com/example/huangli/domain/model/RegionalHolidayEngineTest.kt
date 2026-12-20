package com.example.huangli.domain.model

import com.example.huangli.ui.i18n.ResolvedLanguage
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionalHolidayEngineTest {
    @Test
    fun `resolves China 2026 statutory holidays, makeup workdays, weekends, and memorials`() {
        // 2026 春节放假 & 调休补班
        val cnyRest = RegionalHolidayEngine.resolve(LocalDate.of(2026, 2, 17), ResolvedLanguage.ZH_HANS)
        assertEquals(HolidayBadgeKind.STATUTORY_REST, cnyRest.badgeKind)
        assertEquals("休", cnyRest.badgeText)
        assertEquals("春节", cnyRest.holidayName)
        assertTrue(cnyRest.isRestDay)

        val cnyWork = RegionalHolidayEngine.resolve(LocalDate.of(2026, 2, 14), ResolvedLanguage.ZH_HANS)
        assertEquals(HolidayBadgeKind.MAKEUP_WORKDAY, cnyWork.badgeKind)
        assertEquals("班", cnyWork.badgeText)
        assertTrue(cnyWork.isMakeupWorkday)
        assertFalse(cnyWork.isRestDay)

        // 2026 清明 / 五一 / 端午 / 中秋 / 国庆 / 元旦
        assertEquals("元旦", RegionalHolidayEngine.resolve(LocalDate.of(2026, 1, 1), ResolvedLanguage.ZH_HANS).holidayName)
        assertEquals("清明节", RegionalHolidayEngine.resolve(LocalDate.of(2026, 4, 5), ResolvedLanguage.ZH_HANS).holidayName)
        assertEquals("劳动节", RegionalHolidayEngine.resolve(LocalDate.of(2026, 5, 1), ResolvedLanguage.ZH_HANS).holidayName)
        assertEquals("端午节", RegionalHolidayEngine.resolve(LocalDate.of(2026, 6, 19), ResolvedLanguage.ZH_HANS).holidayName)
        assertEquals("中秋节", RegionalHolidayEngine.resolve(LocalDate.of(2026, 9, 25), ResolvedLanguage.ZH_HANS).holidayName)
        assertEquals("国庆节", RegionalHolidayEngine.resolve(LocalDate.of(2026, 10, 1), ResolvedLanguage.ZH_HANS).holidayName)

        // 普通周末 (2026-12-20 is Sunday)
        val sun = RegionalHolidayEngine.resolve(LocalDate.of(2026, 12, 20), ResolvedLanguage.ZH_HANS)
        assertEquals(HolidayBadgeKind.WEEKEND, sun.badgeKind)
        assertEquals("周末休息", sun.statusSummary)
        assertTrue(sun.isRestDay)

        // 中国伟人逝世纪念日与国家公祭日
        val maoMemorial = RegionalHolidayEngine.resolve(LocalDate.of(2026, 9, 9), ResolvedLanguage.ZH_HANS)
        assertEquals("毛泽东逝世纪念日", maoMemorial.memorialName)
        assertEquals(HolidayBadgeKind.MEMORIAL, maoMemorial.badgeKind)

        val zhouMemorial = RegionalHolidayEngine.resolve(LocalDate.of(2026, 1, 8), ResolvedLanguage.ZH_HANS)
        assertEquals("周恩来逝世纪念日", zhouMemorial.memorialName)

        val nanjingMemorial = RegionalHolidayEngine.resolve(LocalDate.of(2026, 12, 13), ResolvedLanguage.ZH_HANS)
        assertEquals("南京大屠杀死难者国家公祭日", nanjingMemorial.memorialName)
    }

    @Test
    fun `resolves Traditional Chinese and English regional holidays and memorials`() {
        val twDoubleTen = RegionalHolidayEngine.resolve(LocalDate.of(2026, 10, 10), ResolvedLanguage.ZH_HANT, "TW")
        assertEquals("國慶日", twDoubleTen.holidayName)
        assertEquals("休", twDoubleTen.badgeText)

        val hkHandover = RegionalHolidayEngine.resolve(LocalDate.of(2026, 7, 1), ResolvedLanguage.ZH_HANT, "HK")
        assertEquals("香港特別行政區成立紀念日", hkHandover.holidayName)

        val usJuly4 = RegionalHolidayEngine.resolve(LocalDate.of(2026, 7, 4), ResolvedLanguage.EN, "US")
        assertEquals("Independence Day", usJuly4.holidayName)
        assertEquals("Off", usJuly4.badgeText)

        // 2026 US Memorial Day is last Monday of May = May 25, 2026
        val usMemorial = RegionalHolidayEngine.resolve(LocalDate.of(2026, 5, 25), ResolvedLanguage.EN, "US")
        assertEquals("Memorial Day", usMemorial.holidayName)
        assertNotNull(usMemorial.memorialName)

        // 2026 US Thanksgiving is 4th Thursday of Nov = Nov 26, 2026
        val usThanksgiving = RegionalHolidayEngine.resolve(LocalDate.of(2026, 11, 26), ResolvedLanguage.EN, "US")
        assertEquals("Thanksgiving Day", usThanksgiving.holidayName)

        // UK Boxing Day
        val ukBoxing = RegionalHolidayEngine.resolve(LocalDate.of(2026, 12, 26), ResolvedLanguage.EN, "GB")
        assertEquals("Boxing Day", ukBoxing.holidayName)

        // Ordinary weekday in US
        val ordinary = RegionalHolidayEngine.resolve(LocalDate.of(2026, 3, 18), ResolvedLanguage.EN, "US")
        assertEquals(HolidayBadgeKind.NONE, ordinary.badgeKind)
        assertNull(ordinary.holidayName)
    }
}
