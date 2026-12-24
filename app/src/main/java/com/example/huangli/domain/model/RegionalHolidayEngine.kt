package com.example.huangli.domain.model

import com.example.huangli.ui.i18n.ResolvedLanguage
import com.tyme.solar.SolarDay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class HolidayBadgeKind {
    STATUTORY_REST,
    MAKEUP_WORKDAY,
    WEEKEND,
    MEMORIAL,
    NONE,
}

data class RegionalDayInfo(
    val holidayName: String? = null,
    val badgeKind: HolidayBadgeKind = HolidayBadgeKind.NONE,
    val badgeText: String? = null,
    val statusSummary: String? = null,
    val memorialName: String? = null,
    val regionLabel: String = "",
) {
    val isRestDay: Boolean
        get() = badgeKind == HolidayBadgeKind.STATUTORY_REST || badgeKind == HolidayBadgeKind.WEEKEND

    val isMakeupWorkday: Boolean
        get() = badgeKind == HolidayBadgeKind.MAKEUP_WORKDAY
}

/**
 * 按当前应用语言与国家/地区生成对应的：
 * 1. 法定节假日与放假/调休补班安排（中国大陆、港澳台繁体、英语国家/国际）
 * 2. 平常周末休息日标识（遇调休补班自动转为「班」）
 * 3. 对应国家/地区的伟人逝世纪念日与国家哀悼纪念日
 */
object RegionalHolidayEngine {

    @Volatile
    private var remoteCnSchedule: Map<LocalDate, Pair<String, Boolean>> = emptyMap()

    fun applyRemoteCnSchedule(entries: Map<LocalDate, Pair<String, Boolean>>) {
        remoteCnSchedule = entries.toMap()
    }

    fun resolve(
        date: LocalDate,
        lang: ResolvedLanguage,
        countryCode: String = Locale.getDefault().country,
    ): RegionalDayInfo = when (lang) {
        ResolvedLanguage.ZH_HANS -> resolveChinaMainland(date)
        ResolvedLanguage.ZH_HANT -> resolveTraditionalChinese(date, countryCode.uppercase(Locale.US))
        ResolvedLanguage.EN -> resolveEnglishRegion(date, countryCode.uppercase(Locale.US))
    }

    // -------------------------------------------------------------------------
    // 1. 中国大陆（法定节假日放假 / 调休补班 / 周末 / 伟人逝世与国家公祭哀悼日）
    // -------------------------------------------------------------------------
    private fun resolveChinaMainland(date: LocalDate): RegionalDayInfo {
        val memorial = CN_MEMORIALS[date.monthValue to date.dayOfMonth]

        // 优先使用远程热拉取缓存的节假日/调休表，其次使用内置显式表，再次调用 Tyme4j，最后兜底未来年份法定日期
        val explicit = remoteCnSchedule[date] ?: CN_EXPLICIT_SCHEDULE[date]
        if (explicit != null) {
            val (name, isWork) = explicit
            return if (isWork) {
                RegionalDayInfo(
                    holidayName = name,
                    badgeKind = HolidayBadgeKind.MAKEUP_WORKDAY,
                    badgeText = "班",
                    statusSummary = "调休补班 · $name",
                    memorialName = memorial,
                    regionLabel = "中国法定节假日",
                )
            } else {
                RegionalDayInfo(
                    holidayName = name,
                    badgeKind = HolidayBadgeKind.STATUTORY_REST,
                    badgeText = "休",
                    statusSummary = "法定放假 · $name",
                    memorialName = memorial,
                    regionLabel = "中国法定节假日",
                )
            }
        }

        val tymeLegal = runCatching { SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth).legalHoliday }.getOrNull()
        if (tymeLegal != null) {
            val name = tymeLegal.name
            return if (tymeLegal.isWork) {
                RegionalDayInfo(
                    holidayName = name,
                    badgeKind = HolidayBadgeKind.MAKEUP_WORKDAY,
                    badgeText = "班",
                    statusSummary = "调休补班 · $name",
                    memorialName = memorial,
                    regionLabel = "中国法定节假日",
                )
            } else {
                RegionalDayInfo(
                    holidayName = name,
                    badgeKind = HolidayBadgeKind.STATUTORY_REST,
                    badgeText = "休",
                    statusSummary = "法定放假 · $name",
                    memorialName = memorial,
                    regionLabel = "中国法定节假日",
                )
            }
        }

        // 未来年份（Tyme4j 尚未内置国务院调休表的年份）按国家法定假日规则自动推算
        val statutoryFuture = resolveChinaStatutoryFallback(date)
        if (statutoryFuture != null) {
            return RegionalDayInfo(
                holidayName = statutoryFuture,
                badgeKind = HolidayBadgeKind.STATUTORY_REST,
                badgeText = "休",
                statusSummary = "法定节假日 · $statutoryFuture",
                memorialName = memorial,
                regionLabel = "中国法定节假日",
            )
        }

        val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
        if (isWeekend) {
            return RegionalDayInfo(
                holidayName = null,
                badgeKind = HolidayBadgeKind.WEEKEND,
                badgeText = null,
                statusSummary = "周末休息",
                memorialName = memorial,
                regionLabel = "中国法定节假日",
            )
        }

        if (memorial != null) {
            return RegionalDayInfo(
                holidayName = null,
                badgeKind = HolidayBadgeKind.MEMORIAL,
                badgeText = null,
                statusSummary = "哀悼纪念 · $memorial",
                memorialName = memorial,
                regionLabel = "中国法定节假日",
            )
        }

        return RegionalDayInfo(regionLabel = "中国法定节假日")
    }

    private fun resolveChinaStatutoryFallback(date: LocalDate): String? {
        if (date.monthValue == 1 && date.dayOfMonth == 1) return "元旦"
        if (date.monthValue == 5 && date.dayOfMonth in 1..2) return "劳动节"
        if (date.monthValue == 10 && date.dayOfMonth in 1..3) return "国庆节"
        val solar = runCatching { SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth) }.getOrNull() ?: return null
        val term = solar.termDay.takeIf { it.dayIndex == 0 }?.solarTerm?.name
        if (term == "清明") return "清明节"
        val lunar = solar.lunarDay
        if (!lunar.lunarMonth.isLeap) {
            if (lunar.month == 1 && lunar.day in 1..3) return "春节"
            if (lunar.month == 5 && lunar.day == 5) return "端午节"
            if (lunar.month == 8 && lunar.day == 15) return "中秋节"
        }
        // 除夕（次日为正月初一）
        val nextSolar = runCatching {
            val n = date.plusDays(1)
            SolarDay.fromYmd(n.year, n.monthValue, n.dayOfMonth)
        }.getOrNull()
        if (nextSolar != null && !nextSolar.lunarDay.lunarMonth.isLeap &&
            nextSolar.lunarDay.month == 1 && nextSolar.lunarDay.day == 1
        ) {
            return "春节"
        }
        return null
    }

    // -------------------------------------------------------------------------
    // 2. 繁体中文地区（台湾 / 香港等公众假期 + 周末 + 追思纪念日）
    // -------------------------------------------------------------------------
    private fun resolveTraditionalChinese(date: LocalDate, country: String): RegionalDayInfo {
        val isHk = country == "HK" || country == "MO"
        val regionLabel = if (isHk) "香港公眾假期" else "傳統與公眾假期"
        val memorial = ZH_HANT_MEMORIALS[date.monthValue to date.dayOfMonth]

        val holiday = resolveTraditionalHolidayName(date, isHk)
        if (holiday != null) {
            return RegionalDayInfo(
                holidayName = holiday,
                badgeKind = HolidayBadgeKind.STATUTORY_REST,
                badgeText = "休",
                statusSummary = "法定假日 · $holiday",
                memorialName = memorial,
                regionLabel = regionLabel,
            )
        }
        val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
        if (isWeekend) {
            return RegionalDayInfo(
                badgeKind = HolidayBadgeKind.WEEKEND,
                statusSummary = "週末休息",
                memorialName = memorial,
                regionLabel = regionLabel,
            )
        }
        if (memorial != null) {
            return RegionalDayInfo(
                badgeKind = HolidayBadgeKind.MEMORIAL,
                statusSummary = "追思紀念 · $memorial",
                memorialName = memorial,
                regionLabel = regionLabel,
            )
        }
        return RegionalDayInfo(regionLabel = regionLabel)
    }

    private fun resolveTraditionalHolidayName(date: LocalDate, isHk: Boolean): String? {
        val m = date.monthValue
        val d = date.dayOfMonth
        if (m == 1 && d == 1) return "元旦"
        if (!isHk && m == 2 && d == 28) return "和平紀念日"
        if (!isHk && m == 4 && d == 4) return "兒童節"
        if (m == 5 && d == 1) return "勞動節"
        if (isHk && m == 7 && d == 1) return "香港特別行政區成立紀念日"
        if (isHk && m == 10 && d == 1) return "國慶日"
        if (!isHk && m == 10 && d == 10) return "國慶日"
        if (m == 12 && d == 25) return "聖誕節"
        if (isHk && m == 12 && d == 26) return "聖誕節後第一個週日"

        val solar = runCatching { SolarDay.fromYmd(date.year, m, d) }.getOrNull() ?: return null
        if (solar.termDay.dayIndex == 0 && solar.termDay.solarTerm.name == "清明") return "清明節"
        val lunar = solar.lunarDay
        if (!lunar.lunarMonth.isLeap) {
            if (lunar.month == 1 && lunar.day in 1..3) return "農曆春節"
            if (lunar.month == 5 && lunar.day == 5) return "端午節"
            if (lunar.month == 8 && lunar.day == 15) return "中秋節"
            if (isHk && lunar.month == 9 && lunar.day == 9) return "重陽節"
            if (isHk && lunar.month == 4 && lunar.day == 8) return "佛誕"
        }
        val nextSolar = runCatching {
            val n = date.plusDays(1)
            SolarDay.fromYmd(n.year, n.monthValue, n.dayOfMonth)
        }.getOrNull()
        if (nextSolar != null && !nextSolar.lunarDay.lunarMonth.isLeap &&
            nextSolar.lunarDay.month == 1 && nextSolar.lunarDay.day == 1
        ) {
            return "農曆除夕"
        }
        return null
    }

    // -------------------------------------------------------------------------
    // 3. 英文 / 国际地区（按国家码自动适配 US / GB / CA / AU / SG 公共假期 + 纪念哀悼日）
    // -------------------------------------------------------------------------
    private fun resolveEnglishRegion(date: LocalDate, country: String): RegionalDayInfo {
        val (holiday, regionLabel) = when (country) {
            "GB" -> resolveUkHoliday(date) to "UK Public Holidays"
            "SG" -> resolveSgHoliday(date) to "Singapore Public Holidays"
            "CA" -> resolveCaHoliday(date) to "Canada Public Holidays"
            "AU" -> resolveAuHoliday(date) to "Australia Public Holidays"
            else -> resolveUsHoliday(date) to "US & International Holidays"
        }
        val memorial = resolveEnglishMemorial(date, country)

        if (holiday != null) {
            return RegionalDayInfo(
                holidayName = holiday,
                badgeKind = HolidayBadgeKind.STATUTORY_REST,
                badgeText = "Off",
                statusSummary = "Public Holiday · $holiday",
                memorialName = memorial,
                regionLabel = regionLabel,
            )
        }
        val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
        if (isWeekend) {
            return RegionalDayInfo(
                badgeKind = HolidayBadgeKind.WEEKEND,
                statusSummary = "Weekend",
                memorialName = memorial,
                regionLabel = regionLabel,
            )
        }
        if (memorial != null) {
            return RegionalDayInfo(
                badgeKind = HolidayBadgeKind.MEMORIAL,
                statusSummary = "Remembrance · $memorial",
                memorialName = memorial,
                regionLabel = regionLabel,
            )
        }
        return RegionalDayInfo(regionLabel = regionLabel)
    }

    private fun resolveUsHoliday(date: LocalDate): String? = when {
        date.month == Month.JANUARY && date.dayOfMonth == 1 -> "New Year's Day"
        date == nthWeekdayOfMonth(date.year, Month.JANUARY, DayOfWeek.MONDAY, 3) -> "Martin Luther King Jr. Day"
        date == nthWeekdayOfMonth(date.year, Month.FEBRUARY, DayOfWeek.MONDAY, 3) -> "Presidents' Day"
        date == lastWeekdayOfMonth(date.year, Month.MAY, DayOfWeek.MONDAY) -> "Memorial Day"
        date.month == Month.JUNE && date.dayOfMonth == 19 -> "Juneteenth"
        date.month == Month.JULY && date.dayOfMonth == 4 -> "Independence Day"
        date == nthWeekdayOfMonth(date.year, Month.SEPTEMBER, DayOfWeek.MONDAY, 1) -> "Labor Day"
        date.month == Month.NOVEMBER && date.dayOfMonth == 11 -> "Veterans Day"
        date == nthWeekdayOfMonth(date.year, Month.NOVEMBER, DayOfWeek.THURSDAY, 4) -> "Thanksgiving Day"
        date.month == Month.DECEMBER && date.dayOfMonth == 25 -> "Christmas Day"
        else -> null
    }

    private fun resolveUkHoliday(date: LocalDate): String? = when {
        date.month == Month.JANUARY && date.dayOfMonth == 1 -> "New Year's Day"
        date == nthWeekdayOfMonth(date.year, Month.MAY, DayOfWeek.MONDAY, 1) -> "Early May Bank Holiday"
        date == lastWeekdayOfMonth(date.year, Month.MAY, DayOfWeek.MONDAY) -> "Spring Bank Holiday"
        date == lastWeekdayOfMonth(date.year, Month.AUGUST, DayOfWeek.MONDAY) -> "Summer Bank Holiday"
        date.month == Month.DECEMBER && date.dayOfMonth == 25 -> "Christmas Day"
        date.month == Month.DECEMBER && date.dayOfMonth == 26 -> "Boxing Day"
        else -> null
    }

    private fun resolveSgHoliday(date: LocalDate): String? {
        if (date.month == Month.JANUARY && date.dayOfMonth == 1) return "New Year's Day"
        if (date.month == Month.MAY && date.dayOfMonth == 1) return "Labour Day"
        if (date.month == Month.AUGUST && date.dayOfMonth == 9) return "National Day"
        if (date.month == Month.DECEMBER && date.dayOfMonth == 25) return "Christmas Day"
        val solar = runCatching { SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth) }.getOrNull()
        val lunar = solar?.lunarDay
        if (lunar != null && !lunar.lunarMonth.isLeap && lunar.month == 1 && lunar.day in 1..2) {
            return "Chinese New Year"
        }
        return null
    }

    private fun resolveCaHoliday(date: LocalDate): String? = when {
        date.month == Month.JANUARY && date.dayOfMonth == 1 -> "New Year's Day"
        date.month == Month.JULY && date.dayOfMonth == 1 -> "Canada Day"
        date == nthWeekdayOfMonth(date.year, Month.SEPTEMBER, DayOfWeek.MONDAY, 1) -> "Labour Day"
        date == nthWeekdayOfMonth(date.year, Month.OCTOBER, DayOfWeek.MONDAY, 2) -> "Thanksgiving"
        date.month == Month.NOVEMBER && date.dayOfMonth == 11 -> "Remembrance Day"
        date.month == Month.DECEMBER && date.dayOfMonth == 25 -> "Christmas Day"
        else -> null
    }

    private fun resolveAuHoliday(date: LocalDate): String? = when {
        date.month == Month.JANUARY && date.dayOfMonth == 1 -> "New Year's Day"
        date.month == Month.JANUARY && date.dayOfMonth == 26 -> "Australia Day"
        date.month == Month.APRIL && date.dayOfMonth == 25 -> "Anzac Day"
        date.month == Month.DECEMBER && date.dayOfMonth == 25 -> "Christmas Day"
        date.month == Month.DECEMBER && date.dayOfMonth == 26 -> "Boxing Day"
        else -> null
    }

    private fun resolveEnglishMemorial(date: LocalDate, country: String): String? = when {
        date == lastWeekdayOfMonth(date.year, Month.MAY, DayOfWeek.MONDAY) && country != "GB" && country != "AU" ->
            "Memorial Day (National Day of Remembrance)"
        date.month == Month.NOVEMBER && date.dayOfMonth == 11 ->
            "Remembrance Day / Veterans Day"
        date.month == Month.APRIL && date.dayOfMonth == 15 ->
            "Abraham Lincoln Memorial Day"
        date.month == Month.APRIL && date.dayOfMonth == 25 && country == "AU" ->
            "Anzac Day Remembrance"
        date.month == Month.MARCH && date.dayOfMonth == 23 && country == "SG" ->
            "Lee Kuan Yew Remembrance Day"
        date.month == Month.SEPTEMBER && date.dayOfMonth == 8 && country == "GB" ->
            "Queen Elizabeth II Remembrance"
        date.month == Month.DECEMBER && date.dayOfMonth == 5 ->
            "Nelson Mandela Remembrance Day"
        date.month == Month.DECEMBER && date.dayOfMonth == 14 ->
            "George Washington Remembrance Day"
        else -> null
    }

    private fun nthWeekdayOfMonth(year: Int, month: Month, dow: DayOfWeek, n: Int): LocalDate =
        LocalDate.of(year, month, 1).with(TemporalAdjusters.dayOfWeekInMonth(n, dow))

    private fun lastWeekdayOfMonth(year: Int, month: Month, dow: DayOfWeek): LocalDate =
        LocalDate.of(year, month, 1).with(TemporalAdjusters.lastInMonth(dow))

    /** 中国伟人逝世纪念日与国家法定公祭/哀悼纪念日（月, 日） */
    private val CN_MEMORIALS: Map<Pair<Int, Int>, String> = mapOf(
        (1 to 8) to "周恩来逝世纪念日",
        (2 to 19) to "邓小平逝世纪念日",
        (3 to 12) to "孙中山逝世纪念日",
        (5 to 22) to "袁隆平逝世纪念日",
        (7 to 6) to "朱德逝世纪念日",
        (9 to 9) to "毛泽东逝世纪念日",
        (9 to 30) to "烈士纪念日",
        (10 to 19) to "鲁迅逝世纪念日",
        (10 to 31) to "钱学森逝世纪念日",
        (11 to 12) to "刘少奇逝世纪念日",
        (12 to 13) to "南京大屠杀死难者国家公祭日",
    )

    private val ZH_HANT_MEMORIALS: Map<Pair<Int, Int>, String> = mapOf(
        (2 to 28) to "和平紀念日追思",
        (3 to 12) to "孫中山先生逝世紀念日",
        (12 to 13) to "南京大屠殺死難者紀念日",
    )

    /**
     * 2026 年中国法定节假日放假与调休补班表（Pair<节日名, isWork: true=调休补班, false=法定放假>）。
     * 覆盖元旦、春节、清明节、五一劳动节、端午节、中秋节、国庆节。
     */
    private val CN_EXPLICIT_SCHEDULE: Map<LocalDate, Pair<String, Boolean>> = buildMap {
        fun addRest(y: Int, m: Int, days: IntRange, name: String) {
            days.forEach { d -> put(LocalDate.of(y, m, d), name to false) }
        }
        fun addWork(y: Int, m: Int, d: Int, name: String) {
            put(LocalDate.of(y, m, d), name to true)
        }

        // 2026 元旦: 1月1日–1月3日放假调休（1月4日周日补班）
        addRest(2026, 1, 1..3, "元旦")
        addWork(2026, 1, 4, "元旦")

        // 2026 春节: 2月15日(腊月廿八)–2月23日(初七)放假调休，2月14日(周六)、2月28日(周六)补班
        addWork(2026, 2, 14, "春节")
        addRest(2026, 2, 15..23, "春节")
        addWork(2026, 2, 28, "春节")

        // 2026 清明节: 4月4日–4月6日放假
        addRest(2026, 4, 4..6, "清明节")

        // 2026 劳动节: 5月1日–5月5日放假调休，5月9日(周六)补班
        addRest(2026, 5, 1..5, "劳动节")
        addWork(2026, 5, 9, "劳动节")

        // 2026 端午节: 6月19日–6月21日放假
        addRest(2026, 6, 19..21, "端午节")

        // 2026 中秋节: 9月25日–9月27日放假
        addRest(2026, 9, 25..27, "中秋节")

        // 2026 国庆节: 10月1日–10月7日放假调休，9月20日(周日)、10月10日(周六)补班
        addWork(2026, 9, 20, "国庆节")
        addRest(2026, 10, 1..7, "国庆节")
        addWork(2026, 10, 10, "国庆节")

        // 2027 元旦: 1月1日–1月3日放假
        addRest(2027, 1, 1..3, "元旦")
        // 2027 春节 (初一为2月6日): 2月5日(除夕)–2月12日放假调休
        addRest(2027, 2, 5..12, "春节")
        // 2027 清明节: 4月3日–4月5日放假
        addRest(2027, 4, 3..5, "清明节")
        // 2027 劳动节: 5月1日–5月5日放假
        addRest(2027, 5, 1..5, "劳动节")
        // 2027 端午节 (五月初五为6月9日): 6月9日–6月11日放假
        addRest(2027, 6, 9..11, "端午节")
        // 2027 中秋节 (八月十五为9月15日): 9月15日–9月17日放假
        addRest(2027, 9, 15..17, "中秋节")
        // 2027 国庆节: 10月1日–10月7日放假
        addRest(2027, 10, 1..7, "国庆节")
    }
}
