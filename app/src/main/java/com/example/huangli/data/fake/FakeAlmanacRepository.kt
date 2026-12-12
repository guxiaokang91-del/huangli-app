package com.example.huangli.data.fake

import com.example.huangli.domain.model.AlmanacDay
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.model.AlmanacHour
import com.example.huangli.domain.model.AlmanacMetadata
import com.example.huangli.domain.model.Ganzhi
import com.example.huangli.domain.model.HourLuck
import com.example.huangli.domain.model.HourAuspiciousSpirits
import com.example.huangli.domain.model.HourShenshaMetadata
import com.example.huangli.domain.model.HourShenshaResult
import com.example.huangli.domain.model.AuspiciousSpiritMatch
import com.example.huangli.domain.model.DailyAlmanacDetails
import com.example.huangli.domain.model.LunarDate
import com.example.huangli.domain.model.RuleEvidence
import com.example.huangli.domain.model.ReligiousFestival
import com.example.huangli.domain.model.YijiDecision
import com.example.huangli.domain.model.YijiResult
import com.example.huangli.domain.model.YijiRuleMetadata
import com.example.huangli.domain.model.YijiVerdict
import com.example.huangli.domain.repository.AlmanacRepository
import java.time.LocalDate
import java.time.YearMonth

/**
 * 仅用于搭建界面与交互，不包含真实农历或宜忌计算。
 */
object FakeAlmanacRepository : AlmanacRepository {
    private val suitableGroups = listOf(
        listOf("祭祀", "出行", "会友", "纳财", "祈福"),
        listOf("开市", "签约", "沐浴", "扫舍", "栽种"),
        listOf("嫁娶", "入学", "求医", "安床", "修造"),
    )
    private val avoidGroups = listOf(
        listOf("动土", "安葬", "远迁"),
        listOf("诉讼", "破土", "伐木"),
        listOf("开仓", "行丧", "掘井"),
    )
    private val lunarDays = listOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十",
    )
    private val heavenlyStems = listOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
    private val earthlyBranches = listOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")

    override suspend fun getDay(date: LocalDate): AlmanacDay {
        val seed = date.toEpochDay().floorMod(60)
        val groupIndex = seed.floorMod(suitableGroups.size)
        val stemBranch = heavenlyStems[seed.floorMod(heavenlyStems.size)] +
            earthlyBranches[seed.floorMod(earthlyBranches.size)]

        return AlmanacDay(
            date = date,
            lunarDate = LunarDate(
                year = date.year,
                month = 8,
                day = 3,
                isLeapMonth = false,
                displayText = "八月初三（演示）",
            ),
            ganzhi = Ganzhi(
                year = "丙午（演示）",
                month = "丁酉（演示）",
                day = "$stemBranch（演示）",
            ),
            zodiac = "马（演示）",
            solarTerm = if (date.dayOfMonth in 6..8) "白露 · 演示" else null,
            festivals = if (date.dayOfMonth % 9 == 0) listOf("传统节日 · 演示") else emptyList(),
            taoFestivals = listOf(ReligiousFestival("八会日 · 演示", "道教会日演示说明。", "演示日期依据。")),
            buddhistFestivals = listOf(ReligiousFestival("十斋日 · 演示", "佛教斋日演示说明。", "演示日期依据。")),
            details = DailyAlmanacDetails(
                taoDateText = "4723年八月初三（演示）",
                buddhistDateText = "2570年八月初三（演示）",
                constellation = "处女座（演示）",
                starMansion = "胃宿（吉）",
                dayFetalGod = "仓库碓外西北",
                monthFetalGod = "占碓磨",
                liuYao = "赤口",
                dayLu = "亥命互禄",
                nineStar = "三碧木天玑",
                twelveDuty = "开",
                moonPhase = "有明月",
                julianDay = "2461288.5",
                threeYuanNineYun = "下元九运",
                previousSolarTerm = "处暑（演示）",
                nextSolarTerm = "白露（演示）",
                seasonalPeriod = "无",
                twelveDeity = "白虎（黑道）凶",
                auspiciousGods = listOf("月德", "天德"),
                inauspiciousGods = listOf("灾煞", "天火"),
                phenology = "鸿雁来",
                starMansionVerse = "星宿歌诀演示",
            ),
            yiji = buildYiji(suitableGroups[groupIndex], avoidGroups[groupIndex]),
            clash = "冲兔（演示）",
            shaDirection = "煞东（演示）",
            pengZu = listOf("示例百忌条目一", "示例百忌条目二"),
            luckyDirections = listOf("喜神西南", "财神正东", "福神西北"),
            hours = buildHours(seed),
            hourShensha = HourShenshaResult(
                matchedHours = listOf(
                    HourAuspiciousSpirits(
                        "丑时",
                        "01:00–02:59",
                        "乙丑",
                        listOf(
                            AuspiciousSpiritMatch(
                                "天乙贵人",
                                "传统贵人吉神（演示）。",
                                "演示规则命中。",
                                "demo-tianyi",
                            ),
                        ),
                    ),
                ),
                metadata = HourShenshaMetadata(
                    "demo-hour-shensha",
                    "0.1",
                    "演示规则",
                    "仅用于界面预览。",
                ),
            ),
            metadata = AlmanacMetadata(
                sourceName = "本地界面演示数据",
                algorithmVersion = "mock-0.1",
                ruleSetVersion = "demo",
                isMockData = true,
            ),
        )
    }

    override suspend fun getMonth(month: YearMonth): List<AlmanacDaySummary> =
        (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            AlmanacDaySummary(
                date = date,
                lunarDayText = lunarDays[(day - 1).floorMod(lunarDays.size)],
                marker = when {
                    day % 11 == 0 -> "节"
                    day % 7 == 0 -> "宜"
                    else -> null
                },
                dayStem = heavenlyStems[(day - 1).floorMod(heavenlyStems.size)],
                dayBranch = earthlyBranches[(day - 1).floorMod(earthlyBranches.size)],
            )
        }

    private fun buildHours(seed: Int): List<AlmanacHour> {
        val labels = listOf("子时", "丑时", "寅时", "卯时", "辰时", "巳时", "午时", "未时", "申时", "酉时", "戌时", "亥时")
        val ranges = listOf(
            "23–01", "01–03", "03–05", "05–07", "07–09", "09–11",
            "11–13", "13–15", "15–17", "17–19", "19–21", "21–23",
        )
        return labels.indices.map { index ->
            AlmanacHour(
                label = labels[index],
                timeRange = ranges[index],
                luck = when ((seed + index).floorMod(3)) {
                    0 -> HourLuck.AUSPICIOUS
                    1 -> HourLuck.NEUTRAL
                    else -> HourLuck.INAUSPICIOUS
                },
            )
        }
    }

    private fun buildYiji(suitable: List<String>, avoid: List<String>): YijiResult = YijiResult(
        decisions = suitable.map { name ->
            YijiDecision(
                displayName = name,
                verdict = YijiVerdict.SUITABLE,
                evidence = RuleEvidence("demo:yi:$name", "演示条目", "Fake", 100),
            )
        } + avoid.map { name ->
            YijiDecision(
                displayName = name,
                verdict = YijiVerdict.AVOID,
                evidence = RuleEvidence("demo:ji:$name", "演示条目", "Fake", 200),
            )
        },
        metadata = YijiRuleMetadata(
            ruleSetId = "demo",
            providerName = "Fake",
            version = "0.1",
            sourceUrl = "",
            lookupKey = "演示",
            method = "演示数据",
            conflictPolicy = "无",
            caveat = "不可作为真实黄历使用",
        ),
    )

    private fun Long.floorMod(other: Int): Int = Math.floorMod(this, other.toLong()).toInt()

    private fun Int.floorMod(other: Int): Int = Math.floorMod(this, other)
}
