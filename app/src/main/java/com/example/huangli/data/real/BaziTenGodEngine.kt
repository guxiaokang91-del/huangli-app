package com.example.huangli.data.real

/** 五行生克和十神关系，只依赖纯配置数据。 */
internal object BaziTenGodEngine {
    fun elementOfStem(stem: String) = BaziRuleConfig.stems.getValue(stem).element

    fun elementOfBranch(branch: String) = BaziRuleConfig.branches.getValue(branch).element

    fun generatedBy(element: String): String =
        BaziRuleConfig.generates.entries.first { it.value == element }.key

    fun controlledBy(element: String) = BaziRuleConfig.controls.getValue(element)

    fun controllerOf(element: String): String =
        BaziRuleConfig.controls.entries.first { it.value == element }.key

    fun tenGod(dayStem: String, targetStem: String): String {
        val day = BaziRuleConfig.stems.getValue(dayStem)
        val target = BaziRuleConfig.stems.getValue(targetStem)
        val samePolarity = day.yang == target.yang
        return when {
            day.element == target.element -> if (samePolarity) "比肩" else "劫财"
            BaziRuleConfig.generates.getValue(day.element) == target.element -> if (samePolarity) "食神" else "伤官"
            BaziRuleConfig.controls.getValue(day.element) == target.element -> if (samePolarity) "偏财" else "正财"
            BaziRuleConfig.controls.getValue(target.element) == day.element -> if (samePolarity) "七杀" else "正官"
            BaziRuleConfig.generates.getValue(target.element) == day.element -> if (samePolarity) "偏印" else "正印"
            else -> error("无法计算十神：$dayStem 对 $targetStem")
        }
    }

    fun roleGroup(tenGod: String): RoleGroup = when (tenGod) {
        "比肩", "劫财" -> RoleGroup.PEER
        "正印", "偏印", "枭神" -> RoleGroup.RESOURCE
        "食神", "伤官" -> RoleGroup.OUTPUT
        "正财", "偏财" -> RoleGroup.WEALTH
        "正官", "七杀", "偏官" -> RoleGroup.OFFICER
        else -> error("未知十神：$tenGod")
    }

    fun roleGroupForElement(dayElement: String, targetElement: String): RoleGroup = when {
        dayElement == targetElement -> RoleGroup.PEER
        BaziRuleConfig.generates.getValue(targetElement) == dayElement -> RoleGroup.RESOURCE
        BaziRuleConfig.generates.getValue(dayElement) == targetElement -> RoleGroup.OUTPUT
        BaziRuleConfig.controls.getValue(dayElement) == targetElement -> RoleGroup.WEALTH
        else -> RoleGroup.OFFICER
    }

    fun representativeStem(element: String, yang: Boolean = true): String =
        BaziRuleConfig.stems.entries.first { it.value.element == element && it.value.yang == yang }.key
}
