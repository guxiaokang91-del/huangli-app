package com.example.huangli.data.real

enum class HomeFestivalMood { NORMAL, CELEBRATION, MEMORIAL }

data class HomeFestivalStyle(
    val mood: HomeFestivalMood,
    val festivalName: String = "",
    val title: String = "",
    val subtitle: String = "",
)

/** 首页视觉只由明确的节日名称触发，普通纪念日不会误切成追思样式。 */
object FestivalHomeStyleRule {
    fun resolve(
        festivals: List<String>,
        solarTerm: String?,
        regionalMemorial: String? = null,
        regionalHoliday: String? = null,
    ): HomeFestivalStyle {
        val names = (festivals + listOfNotNull(solarTerm)).filter { it.isNotBlank() }
        val memorial = regionalMemorial?.takeIf { it.isNotBlank() } ?: names.firstOrNull(::isGreatPersonMemorial)
        if (memorial != null) {
            return HomeFestivalStyle(
                mood = HomeFestivalMood.MEMORIAL,
                festivalName = memorial,
                title = "静思致敬",
                subtitle = "缅怀先贤，心存敬意",
            )
        }
        val celebration = names.firstOrNull { name -> CELEBRATION_KEYWORDS.any(name::contains) }
            ?: regionalHoliday?.takeIf { it.isNotBlank() }
        if (celebration != null) {
            return HomeFestivalStyle(
                mood = HomeFestivalMood.CELEBRATION,
                festivalName = celebration,
                title = "佳节 · $celebration",
                subtitle = "愿家国安泰，岁月顺遂",
            )
        }
        return HomeFestivalStyle(HomeFestivalMood.NORMAL)
    }

    private fun isGreatPersonMemorial(name: String): Boolean {
        val memorialWord = name.contains("逝世纪念") || name.contains("忌辰") || name.contains("逝世日")
        return memorialWord && GREAT_PERSON_NAMES.any(name::contains)
    }

    private val CELEBRATION_KEYWORDS = listOf(
        "春节", "除夕", "元宵节", "清明节", "清明", "劳动节", "五一",
        "端午节", "七夕节", "中秋节", "重阳节", "国庆节", "十一国庆",
    )

    private val GREAT_PERSON_NAMES = listOf(
        "毛泽东", "周恩来", "朱德", "邓小平", "刘少奇", "孙中山",
        "彭德怀", "陈毅", "鲁迅", "钱学森", "袁隆平", "雷锋",
    )
}
