package com.example.huangli.data.real

import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.DirectionWealthAdvice
import com.example.huangli.domain.model.FiveElement

/** 按用户给定的十二个纯五行甲子日计算方向旺财提醒。 */
object DirectionWealthRule {
    fun evaluate(
        dayMaster: String,
        strength: DayMasterStrength,
        dayPillar: String,
    ): DirectionWealthAdvice {
        val masterElement = elementOfStem(dayMaster)
        val wealthElement = controlledBy(masterElement)
        val resourceElement = generatedBy(masterElement)
        val targets = if (strength.isWeakSide) {
            setOf(resourceElement, masterElement)
        } else {
            setOf(wealthElement)
        }
        val dayElement = SPECIAL_DAYS[dayPillar]
        if (dayElement == null || dayElement !in targets) {
            return DirectionWealthAdvice(
                dayPillar = dayPillar,
                dayElement = dayElement,
                targetElements = targets,
                matchedRole = null,
                isRecommendedDay = false,
                title = "今日无方向旺财提醒",
                message = "今日未匹配命主的方向旺财条件。",
            )
        }

        val role = when {
            !strength.isWeakSide -> "财星"
            dayElement == resourceElement -> "印星"
            else -> "比劫"
        }

        val roleText = when (role) {
            "印星" -> "印星生扶日"
            "比劫" -> "比劫扶身日"
            else -> "财星日"
        }
        return DirectionWealthAdvice(
            dayPillar = dayPillar,
            dayElement = dayElement,
            targetElements = targets,
            matchedRole = role,
            isRecommendedDay = true,
            title = "方向旺财 · $dayPillar 向${dayElement.direction}",
            message = "命主$dayMaster${masterElement.displayName}${strength.displayName}，今日$dayPillar 为${dayElement.displayName}日、$roleText，宜往${dayElement.direction}行走。",
        )
    }

    internal fun elementOfSpecialDay(dayPillar: String): FiveElement? = SPECIAL_DAYS[dayPillar]

    private fun elementOfStem(stem: String): FiveElement = when (stem.take(1)) {
        "甲", "乙" -> FiveElement.WOOD
        "丙", "丁" -> FiveElement.FIRE
        "戊", "己" -> FiveElement.EARTH
        "庚", "辛" -> FiveElement.METAL
        "壬", "癸" -> FiveElement.WATER
        else -> error("未知日主天干：$stem")
    }

    /** 日主所克的五行为财星。 */
    private fun controlledBy(element: FiveElement): FiveElement = when (element) {
        FiveElement.WOOD -> FiveElement.EARTH
        FiveElement.FIRE -> FiveElement.METAL
        FiveElement.EARTH -> FiveElement.WATER
        FiveElement.METAL -> FiveElement.WOOD
        FiveElement.WATER -> FiveElement.FIRE
    }

    /** 生助日主的五行为印星。 */
    private fun generatedBy(element: FiveElement): FiveElement = when (element) {
        FiveElement.WOOD -> FiveElement.WATER
        FiveElement.FIRE -> FiveElement.WOOD
        FiveElement.EARTH -> FiveElement.FIRE
        FiveElement.METAL -> FiveElement.EARTH
        FiveElement.WATER -> FiveElement.METAL
    }

    private val SPECIAL_DAYS = mapOf(
        "庚申" to FiveElement.METAL,
        "辛酉" to FiveElement.METAL,
        "甲寅" to FiveElement.WOOD,
        "乙卯" to FiveElement.WOOD,
        "壬子" to FiveElement.WATER,
        "癸亥" to FiveElement.WATER,
        "丙午" to FiveElement.FIRE,
        "丁巳" to FiveElement.FIRE,
        "戊辰" to FiveElement.EARTH,
        "己丑" to FiveElement.EARTH,
        "己未" to FiveElement.EARTH,
        "戊戌" to FiveElement.EARTH,
    )
}
