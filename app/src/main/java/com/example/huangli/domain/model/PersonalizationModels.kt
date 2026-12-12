package com.example.huangli.domain.model

enum class AppLanguage(val displayName: String) {
    SYSTEM("跟随系统"),
    SIMPLIFIED_CHINESE("简体中文"),
    TRADITIONAL_CHINESE("繁體中文"),
    ENGLISH("English"),
}

enum class AppThemeMode(val displayName: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色"),
    DARK("深色"),
}

enum class WidgetVisualTheme(val displayName: String, val shortName: String) {
    VERMILION_GOLD("朱砂宫墙", "朱砂"),
    OBSIDIAN_GOLD("玄金曜黑", "玄金"),
    CELADON_JADE("青玉宋韵", "青玉"),
    FROSTED_GLASS("琉璃通透", "琉璃"),
}

data class SavedBazi(
    val id: String,
    val label: String,
    val birthDate: String,
    val birthHour: Int,
    val birthMinute: Int,
    val gender: BaziGender,
)

data class PersonalizationState(
    val displayName: String = "",
    val defaultGender: BaziGender = BaziGender.MALE,
    val occupation: String = "",
    val hobbies: List<String> = emptyList(),
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val largeText: Boolean = false,
    val dailyReminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val directionWealthReminderEnabled: Boolean = false,
    val directionWealthReminderHour: Int = 8,
    val directionWealthReminderMinute: Int = 0,
    val activeBazi: SavedBazi? = null,
    val savedBazi: List<SavedBazi> = emptyList(),
    val personalBirthProfile: PersonalBirthProfile? = null,
    val widgetTheme: WidgetVisualTheme = WidgetVisualTheme.VERMILION_GOLD,
) {
    val personalBazi: SavedBazi? get() = personalBirthProfile?.toSavedBazi(displayName)

    // 老用户尚未设置出生资料时保留原提醒绑定；设置后不再跟随最近查看的排盘。
    val directionWealthBazi: SavedBazi? get() = personalBazi ?: activeBazi
}

val PROFILE_OCCUPATIONS: List<String> = listOf(
    "企业职员",
    "个体经商",
    "自由职业",
    "专业技术",
    "公务员/事业",
    "教育/医疗",
    "在校学生",
    "全职家庭",
    "退休人员",
    "其他职业",
)

val PROFILE_HOBBIES: List<String> = listOf(
    "传统国学",
    "命理择吉",
    "养生保健",
    "理财记账",
    "旅行摄影",
    "美食烹饪",
    "阅读写作",
    "运动健身",
    "茶道园艺",
    "音乐影视",
    "其他爱好",
)
