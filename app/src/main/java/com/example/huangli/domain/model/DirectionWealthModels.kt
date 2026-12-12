package com.example.huangli.domain.model

enum class FiveElement(val displayName: String, val direction: String) {
    WOOD("木", "东方"),
    FIRE("火", "南方"),
    EARTH("土", "城市中心"),
    METAL("金", "西方"),
    WATER("水", "北方"),
}

data class DirectionWealthAdvice(
    val dayPillar: String,
    val dayElement: FiveElement?,
    val targetElements: Set<FiveElement>,
    val matchedRole: String?,
    val isRecommendedDay: Boolean,
    val title: String,
    val message: String,
)
