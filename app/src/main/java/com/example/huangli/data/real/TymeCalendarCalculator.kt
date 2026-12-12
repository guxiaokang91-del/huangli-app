package com.example.huangli.data.real

import com.example.huangli.domain.calculator.CalculationContext
import com.example.huangli.domain.calculator.CalendarAlgorithmMetadata
import com.example.huangli.domain.calculator.CalendarCalculator
import com.example.huangli.domain.model.AlmanacHour
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.model.DailyAlmanacDetails
import com.example.huangli.domain.model.Ganzhi
import com.example.huangli.domain.model.HourLuck
import com.example.huangli.domain.model.HourPillar
import com.example.huangli.domain.model.LunarDate
import com.example.huangli.domain.model.ReligiousFestival
import com.nlf.calendar.Foto
import com.nlf.calendar.Solar as LunarJavaSolar
import com.nlf.calendar.Tao
import com.tyme.solar.SolarDay
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class TymeCalendarCalculator : CalendarCalculator {
    override val metadata = CalendarAlgorithmMetadata(
        providerName = "Tyme4j",
        version = "1.5.1",
        sourceUrl = "https://github.com/6tail/tyme4j",
        license = "MIT",
        supportedYears = 1..9999,
        basis = "Asia/Shanghai 民用日；干支年以立春所在日换年，干支月以节令所在日换月；日柱按民用日零点换日。",
    )

    override fun calculate(date: LocalDate, context: CalculationContext): CalendarFacts {
        validate(date, context)

        val solarDay = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val lunarDay = solarDay.lunarDay
        val lunarMonth = lunarDay.lunarMonth
        val cycleDay = solarDay.sixtyCycleDay
        val yearCycle = cycleDay.year
        val monthCycle = cycleDay.month
        val dayCycle = cycleDay.sixtyCycle
        val dayStem = dayCycle.heavenStem
        val dayBranch = dayCycle.earthBranch
        val termDay = solarDay.termDay
        val solarTerm = termDay
            .takeIf { it.dayIndex == 0 }
            ?.solarTerm
            ?.name
        val religiousSolar = LunarJavaSolar.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val religiousLunar = religiousSolar.lunar
        val festivals = (
            listOfNotNull(
            solarDay.festival?.name,
            lunarDay.festival?.name,
            ) + religiousSolar.festivals + religiousSolar.otherFestivals +
                religiousLunar.festivals + religiousLunar.otherFestivals
            ).distinct()
        val tao = Tao.fromLunar(religiousLunar)
        val foto = Foto.fromLunar(religiousLunar)
        val taoFestivals = buildTaoFestivals(tao)
        val buddhistFestivals = buildBuddhistFestivals(foto)
        val cycleHours = cycleDay.hours
        val almanacHours = religiousLunar.times.map { hour ->
            AlmanacHour(
                label = "${hour.zhi}时",
                timeRange = "${hour.minHm}–${hour.maxHm}",
                luck = if (hour.tianShenLuck == "吉") {
                    HourLuck.AUSPICIOUS
                } else {
                    HourLuck.INAUSPICIOUS
                },
                pillar = hour.ganZhi,
                heavenlyDeity = hour.tianShen,
                eclipticType = hour.tianShenType,
                clash = hour.chongDesc,
                shaDirection = "煞${hour.sha}",
                suitable = hour.yi,
                avoid = hour.ji,
            )
        }
        val hourPillars = cycleHours.mapIndexed { index, hour ->
            HourPillar(
                hourLabel = "${hour.sixtyCycle.earthBranch.name}时",
                timeRange = HOUR_RANGES[index],
                pillar = hour.sixtyCycle.name,
                heavenlyStem = hour.sixtyCycle.heavenStem.name,
                earthlyBranch = hour.sixtyCycle.earthBranch.name,
            )
        }

        return CalendarFacts(
            date = date,
            lunarDate = LunarDate(
                year = lunarMonth.year,
                month = lunarMonth.month,
                day = lunarDay.day,
                isLeapMonth = lunarMonth.isLeap,
                displayText = lunarMonth.name + lunarDay.name,
            ),
            lunarMonthText = lunarMonth.name,
            lunarDayText = lunarDay.name,
            ganzhi = Ganzhi(
                year = yearCycle.name,
                month = monthCycle.name,
                day = dayCycle.name,
            ),
            yearCycleIndex = yearCycle.index,
            monthCycleIndex = monthCycle.index,
            dayCycleIndex = dayCycle.index,
            yearNaYinElement = yearCycle.sound.name.takeLast(1),
            monthBranch = monthCycle.earthBranch.name,
            zodiac = yearCycle.earthBranch.zodiac.name,
            solarTerm = solarTerm,
            festivals = festivals,
            taoFestivals = taoFestivals,
            buddhistFestivals = buddhistFestivals,
            details = DailyAlmanacDetails(
                taoDateText = "${tao.year}年${tao.monthInChinese}月${tao.dayInChinese}",
                buddhistDateText = "${foto.year}年${foto.monthInChinese}月${foto.dayInChinese}",
                constellation = religiousSolar.xingZuo,
                starMansion = "${religiousLunar.xiu}${religiousLunar.animal}（${religiousLunar.xiuLuck}）",
                dayFetalGod = religiousLunar.dayPositionTai,
                monthFetalGod = religiousLunar.monthPositionTai,
                liuYao = religiousLunar.liuYao,
                dayLu = religiousLunar.dayLu,
                nineStar = religiousLunar.dayNineStar.toString(),
                twelveDuty = religiousLunar.zhiXing,
                moonPhase = religiousLunar.yueXiang,
                julianDay = String.format(Locale.US, "%.1f", religiousSolar.julianDay),
                threeYuanNineYun = threeYuanNineYun(date.year),
                previousSolarTerm = formatSolarTerm(religiousLunar.prevJieQi),
                nextSolarTerm = formatSolarTerm(religiousLunar.nextJieQi),
                seasonalPeriod = listOfNotNull(
                    religiousLunar.fu?.toFullString(),
                    religiousLunar.shuJiu?.toFullString(),
                ).joinToString(" · ").ifBlank { "无" },
                twelveDeity = "${religiousLunar.dayTianShen}（${religiousLunar.dayTianShenType}）${religiousLunar.dayTianShenLuck}",
                auspiciousGods = religiousLunar.dayJiShen,
                inauspiciousGods = religiousLunar.dayXiongSha,
                phenology = religiousLunar.wuHou,
                starMansionVerse = religiousLunar.xiuSong,
            ),
            clash = "冲${dayBranch.opposite.zodiac.name}",
            shaDirection = "煞${dayBranch.ominous.name}",
            pengZu = listOf(
                dayCycle.pengZu.pengZuHeavenStem.name,
                dayCycle.pengZu.pengZuEarthBranch.name,
            ),
            luckyDirections = listOf(
                "喜神${dayStem.joyDirection.name}",
                "财神${dayStem.wealthDirection.name}",
                "福神${dayStem.mascotDirection.name}",
            ),
            hours = almanacHours,
            hourPillars = hourPillars,
        )
    }

    /**
     * 月览轻量路径：保持农历、节气、普通节日、日柱口径一致，但不创建道历、佛历、
     * 十二时辰、星宿与其他只在“当日信息”中使用的对象。
     */
    override fun calculateSummary(date: LocalDate, context: CalculationContext): AlmanacDaySummary {
        validate(date, context)
        val solarDay = SolarDay.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val lunarDay = solarDay.lunarDay
        val cycleDay = solarDay.sixtyCycleDay.sixtyCycle
        val termDay = solarDay.termDay
        val solarTerm = termDay.takeIf { it.dayIndex == 0 }?.solarTerm?.name
        val religiousSolar = LunarJavaSolar.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val religiousLunar = religiousSolar.lunar
        val festivals = (
            listOfNotNull(solarDay.festival?.name, lunarDay.festival?.name) +
                religiousSolar.festivals + religiousSolar.otherFestivals +
                religiousLunar.festivals + religiousLunar.otherFestivals
            ).distinct()
        return AlmanacDaySummary(
            date = date,
            lunarDayText = solarTerm ?: if (lunarDay.day == 1) lunarDay.lunarMonth.name else lunarDay.name,
            marker = when {
                festivals.isNotEmpty() -> "节"
                solarTerm != null -> "气"
                else -> null
            },
            dayStem = cycleDay.heavenStem.name,
            dayBranch = cycleDay.earthBranch.name,
            yearBranch = solarDay.sixtyCycleDay.year.earthBranch.name,
        )
    }

    private fun validate(date: LocalDate, context: CalculationContext) {
        require(context.zoneId == CHINA_ZONE) { "当前历法口径仅支持 Asia/Shanghai 时区" }
        require(date.year in metadata.supportedYears) {
            "支持年份为 ${metadata.supportedYears.first}–${metadata.supportedYears.last}"
        }
    }

    private companion object {
        val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")
        val HOUR_RANGES = listOf(
            "23:00–00:59", "01:00–02:59", "03:00–04:59", "05:00–06:59",
            "07:00–08:59", "09:00–10:59", "11:00–12:59", "13:00–14:59",
            "15:00–16:59", "17:00–18:59", "19:00–20:59", "21:00–22:59",
        )
    }

    private fun buildTaoFestivals(tao: Tao): List<ReligiousFestival> {
        val lunarDate = "农历${tao.monthInChinese}月${tao.dayInChinese}"
        return buildList {
            addAll(tao.festivals.map { festival ->
                ReligiousFestival(
                    name = festival.name,
                    description = festival.remark.ifBlank { "${festival.name}是道教历表收录的纪念日。" },
                    dateBasis = "$lunarDate；节日表或当日节气、干支规则命中。",
                )
            })
            if (tao.isDayMingWu) add(ReligiousFestival("明戊日", "明戊日是指传统干支纪日法中，天干为“戊”的日子。具体包括戊子、戊寅、戊辰、戊午、戊申、戊戌这六天，合称为“六戊”。", "日干为${tao.lunar.dayGan}。"))
            if (tao.isDayAnWu) add(ReligiousFestival("暗戊日", "暗戊日是道教禁忌术语，指农历每月特定的禁忌日期，虽干支无“戊”字但同样需避忌 。", "$lunarDate，日支为${tao.lunar.dayZhi}。"))
            if (tao.isDaySanHui) add(ReligiousFestival("三会日", "道历三会日为正月初七、七月初七和十月十五。", "$lunarDate 命中三会日表。"))
            if (tao.isDaySanYuan) add(ReligiousFestival("三元日", "三元日对应上元、中元、下元的重要日期。", "$lunarDate 命中正月十五、七月十五或十月十五。"))
            if (tao.isDayBaJie) add(ReligiousFestival("八节日", "二至、二分与四立合称八节，道历按当天节气标记。", "当日节气为${tao.lunar.jieQi}。"))
            if (tao.isDayWuLa) add(ReligiousFestival("五腊日", "道历五腊日为正月初一、五月初五、七月初七、十月初一和腊月初八。", "$lunarDate 命中五腊日表。"))
            if (tao.isDayBaHui) add(ReligiousFestival("八会日", "八会日是道教信仰中的八个特殊吉日，分别对应天、地、人、日、月、星辰、五行和四时，被视为与神灵沟通、修身祈福的重要节点 。", "当日干支为${tao.lunar.dayInGanZhi}。"))
            if (tao.isDayTianShe) add(ReligiousFestival("天赦日", "天赦日，是中国传统择日文化中的一个特殊的“百无禁忌”的大吉日，被视为上天赦免众生罪过的日子，民间亦称之为“天地和德之辰”或“四大吉日”之一。", "节令月支${tao.lunar.monthZhi}，日柱${tao.lunar.dayInGanZhi}。"))
        }.distinctBy { it.name }
    }

    private fun buildBuddhistFestivals(foto: Foto): List<ReligiousFestival> {
        val lunarDate = "农历${foto.monthInChinese}月${foto.dayInChinese}"
        return buildList {
            addAll(foto.otherFestivals.map { name ->
                ReligiousFestival(name, "$name 是佛历节日表收录的纪念日。", "$lunarDate 命中佛教纪念日表。")
            })
            addAll(foto.festivals.map { festival ->
                val description = listOf(festival.result, festival.remark)
                    .filter { it.isNotBlank() }
                    .joinToString("；")
                    .ifBlank { "${festival.name}是佛历因果犯忌表收录的日期。" }
                ReligiousFestival(festival.name, description, "$lunarDate 命中佛历节日与斋忌表。")
            })
            if (foto.isMonthZhai) add(ReligiousFestival("月斋", "正月、五月、九月为月斋月份。", "$lunarDate，当前农历月为月斋月。"))
            if (foto.isDayZhaiShuoWang) add(ReligiousFestival("朔望斋", "农历初一为朔、十五为望，均列为朔望斋。", "$lunarDate 命中初一或十五。"))
            if (foto.isDayZhaiSix) add(ReligiousFestival("六斋日", "每月初八、十四、十五、廿三及月末两日为六斋日。", "$lunarDate 命中六斋日规则。"))
            if (foto.isDayZhaiTen) add(ReligiousFestival("十斋日", "每月初一、初八、十四、十五、十八、廿三、廿四、廿八、廿九、三十为十斋日。", "$lunarDate 命中十斋日规则。"))
            if (foto.isDayZhaiGuanYin) add(ReligiousFestival("观音斋", "观音斋按全年二十四个固定农历日期查定。", "$lunarDate 命中观音斋日表。"))
        }.distinctBy { it.name }
    }

    private fun formatSolarTerm(term: com.nlf.calendar.JieQi): String =
        "${term.name}（${term.solar.toYmdHms()}）"

    private fun threeYuanNineYun(year: Int): String {
        val period = Math.floorMod(year - 1864, 180) / 20
        val yuan = listOf("上元", "中元", "下元")[period / 3]
        val yun = listOf("一", "二", "三", "四", "五", "六", "七", "八", "九")[period]
        return "$yuan${yun}运"
    }
}
