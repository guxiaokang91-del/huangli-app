package com.example.huangli.domain.model

import java.time.LocalDate
import java.time.ZoneId

enum class BaziGender(val displayName: String) {
    MALE("男"),
    FEMALE("女"),
}

data class BaziRequest(
    val birthDate: LocalDate,
    val birthHour: Int,
    val birthMinute: Int,
    val gender: BaziGender,
    val zoneId: ZoneId = ZoneId.of("Asia/Shanghai"),
) {
    init {
        require(birthHour in 0..23) { "birthHour must be between 0 and 23" }
        require(birthMinute in 0..59) { "birthMinute must be between 0 and 59" }
    }

    val hourBranchIndex: Int
        get() = BaziTimeOptions.indexForHourOfDay(birthHour)
}

data class HiddenStem(
    val stem: String,
    val tenGod: String,
)

enum class ShenshaNature(val displayName: String) {
    AUSPICIOUS("吉神"),
    NEUTRAL("中性"),
    INAUSPICIOUS("凶煞"),
}

data class BaziShensha(
    val name: String,
    val meaning: String,
    val evidence: String,
    val nature: ShenshaNature,
)

data class BaziPillar(
    val title: String,
    val tenGod: String,
    val heavenlyStem: String,
    val earthlyBranch: String,
    val hiddenStems: List<HiddenStem>,
    val naYin: String,
    val voidBranches: String,
    val shenSha: List<BaziShensha>,
)

data class BoneWeightPart(
    val label: String,
    val source: String,
    val qian: Int,
)

data class BoneWeightResult(
    val totalQian: Int,
    val parts: List<BoneWeightPart>,
    val poem: String,
) {
    val displayWeight: String
        get() = "${totalQian / 10}两${totalQian % 10}钱"
}

data class AnnualFortune(
    val year: Int,
    val age: Int,
    val pillar: String,
    val chartPillar: BaziPillar,
    val heavenlyStemNote: String,
    val earthlyBranchNote: String,
)

data class MonthlyFortune(
    val pillar: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
)

data class DailyFortune(
    val date: LocalDate,
    val pillar: String,
)

data class FortuneSelectionChart(
    val months: List<MonthlyFortune>,
    val days: List<DailyFortune>,
    val selectedMonth: MonthlyFortune,
    val selectedDay: DailyFortune,
    val monthChartPillar: BaziPillar,
    val dayChartPillar: BaziPillar,
    /** 原局 + 所选大运 + 所选流年重算，不掺入流月、流日。 */
    val annualStrength: DayMasterStrengthResult,
    val heavenlyStemNote: String,
    val earthlyBranchNote: String,
)

data class DecadeFortunePeriod(
    val pillar: String,
    val startAge: Int,
    val endAge: Int,
    val startYear: Int,
    val endYear: Int,
    val chartPillar: BaziPillar,
    val heavenlyStemNote: String,
    val earthlyBranchNote: String,
    val annualFortunes: List<AnnualFortune>,
)

data class LuckCycle(
    val direction: String,
    val startTimeText: String,
    val childLimitText: String,
    val decades: List<DecadeFortunePeriod>,
)

enum class DayMasterStrength(val displayName: String) {
    FOLLOW_STRONG("从强"),
    STRONG("身强"),
    SLIGHTLY_STRONG("身偏强"),
    BALANCED("均衡"),
    SLIGHTLY_WEAK("身偏弱"),
    WEAK("身弱"),
    EXTREMELY_WEAK("从弱"),
    ;

    val isWeakSide: Boolean
        get() = this in setOf(SLIGHTLY_WEAK, WEAK, EXTREMELY_WEAK)

    val isStrongSide: Boolean
        get() = this in setOf(FOLLOW_STRONG, STRONG, SLIGHTLY_STRONG)
}

data class DayMasterStrengthResult(
    val level: DayMasterStrength,
    val supportPercent: Int,
    val summary: String,
    val weightedIndex: Double,
    /** 含月令独立修正后的工程相对力量，仅用于本规则版本内解释。 */
    val effectiveSupportPower: Double,
    val effectiveAdversePower: Double,
    val balanceDirection: String,
    val balanceEntryAmount: Double,
    val balanceCenterAmount: Double,
    val balanceEntryPercent: Int,
    val deLing: Boolean,
    val deDi: Boolean,
    val deZhu: Boolean,
    val hasRoot: Boolean,
    val strongRootCount: Int,
    val weakRootCount: Int,
    val monthCommandText: String,
    val rootText: String,
    val evidence: List<String>,
)

data class ElementUseScore(
    val element: String,
    val score: Double,
    val role: String,
    val fuyiScore: Double,
    val tiaohouScore: Double,
    val tongguanScore: Double,
    val patternScore: Double,
    val penalties: List<String>,
    val explanation: String,
)

data class BaziUseGodAnalysis(
    val followPattern: String,
    val followEvidence: List<String>,
    val fuyiUseGod: String,
    val fuyiJoyGod: String,
    val fuyiReason: String,
    val tiaohouPrimary: String,
    val tiaohouSecondary: String,
    val tiaohouThird: String,
    val tiaohouStatus: String,
    val tiaohouReason: String,
    val tongguanUseGod: String,
    val tongguanReason: String,
    val comprehensiveUseGod: String,
    val comprehensiveJoyGod: String,
    val ranking: List<ElementUseScore>,
    val interactionEvidence: List<String>,
    val transformationEvidence: List<String>,
)

data class BaziPattern(
    val name: String,
    val basis: String,
)

data class DayMasterSpirit(
    val name: String,
    val targetBranches: List<String>,
    val displayText: String,
    val isAfflicted: Boolean = false,
    val afflictionText: String? = null,
)

data class DayMasterProfile(
    val strength: DayMasterStrengthResult,
    val pattern: BaziPattern,
    val useGod: BaziUseGodAnalysis,
    val luShen: DayMasterSpirit,
    val wuGui: DayMasterSpirit,
    val tianYi: DayMasterSpirit,
    val wenChang: DayMasterSpirit,
)

enum class TraditionalNoticeLevel { INFO, CAUTION }

/** 传统规则提示只保存规则结论与命中依据，不参与旺衰、喜用或现实概率评分。 */
data class TraditionalRuleNotice(
    val title: String,
    val message: String,
    val evidence: String,
    val ruleId: String,
    val level: TraditionalNoticeLevel = TraditionalNoticeLevel.INFO,
)

data class BaziChart(
    val request: BaziRequest,
    val lunarBirthText: String,
    val pillars: List<BaziPillar>,
    val dayMaster: String,
    val fetalOrigin: String,
    val ownSign: String,
    val bodySign: String,
    val heavenlyStemNote: String,
    val earthlyBranchNote: String,
    val dayMasterProfile: DayMasterProfile,
    val boneWeight: BoneWeightResult,
    val luckCycle: LuckCycle,
    val traditionalNotices: List<TraditionalRuleNotice> = emptyList(),
)
