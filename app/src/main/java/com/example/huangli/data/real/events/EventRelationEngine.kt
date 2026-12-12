package com.example.huangli.data.real.events

import com.example.huangli.domain.model.*

internal object EventRelationEngine {
    fun analyze(pillars: List<EventPillar>): List<EventRelation> = buildList {
        val branches = pillars.map { it.pillar.takeLast(1) }
        fun addRelation(kind: String, indices: List<Int>) {
            add(EventRelation(kind, indices, indices.joinToString("、") { "${pillars[it].label}${pillars[it].pillar}" } + "：$kind"))
        }
        for (left in pillars.indices) for (right in left + 1 until pillars.size) {
            val indices = listOf(left, right)
            val pair = setOf(branches[left], branches[right])
            val stems = setOf(pillars[left].pillar.take(1), pillars[right].pillar.take(1))
            if (pair in EventRuleConfig.combines) addRelation("六合", indices)
            if (pair in EventRuleConfig.clashes) addRelation("冲", indices)
            if (pair in EventRuleConfig.harms) addRelation("害", indices)
            if (pair in EventRuleConfig.breaks) addRelation("破", indices)
            if (pair == setOf("子", "卯")) addRelation("刑", indices)
            if (branches[left] == branches[right] && branches[left] in setOf("辰", "午", "酉", "亥")) addRelation("自刑", indices)
            if (stems in EventRuleConfig.stemCombines) addRelation("天干合", indices)
            if (stems in EventRuleConfig.stemClashes) addRelation("天干冲", indices)
            if (pillars[left].pillar == pillars[right].pillar) addRelation("伏吟", indices)
            // 反吟采用天克地冲的严格口径，不以单独冲支判反吟。
            if (pair in EventRuleConfig.clashes && stems in EventRuleConfig.stemClashes) addRelation("反吟", indices)
        }
        listOf("三合" to EventRuleConfig.tripleCombines, "三会" to EventRuleConfig.meetings, "三刑" to EventRuleConfig.punishments).forEach { (kind, groups) ->
            groups.filter { group -> group.all(branches::contains) }.forEach { group ->
                addRelation(kind, pillars.indices.filter { branches[it] in group })
            }
        }
    }
}
