package com.example.huangli.data.real

internal data class TiaohouRule(
    val primary: String,
    val secondary: String,
    val third: String,
    val note: String,
)

/**
 * 《穷通宝鉴》调候检索表。调候只处理寒暖燥湿，不直接替代扶抑喜忌。
 * 表内为十日干 × 十二月支共 120 组，月份顺序固定为寅至丑。
 */
internal object TiaohouRules {
    private val MONTHS = "寅卯辰巳午未申酉戌亥子丑".map(Char::toString)

    val table: Map<String, Map<String, TiaohouRule>> = mapOf(
        "甲" to row("丙癸", "庚丙丁", "庚丁壬", "癸丁庚", "癸丁庚", "癸庚丁", "庚丁壬", "庚丙丁", "庚甲丁", "庚丁丙", "丁庚丙", "丁庚丙"),
        "乙" to row("丙癸", "丙癸", "癸丙戊", "癸", "癸丙", "癸丙己", "丙癸己", "癸丙丁", "癸辛", "丙戊", "丙", "丙"),
        "丙" to row("壬庚", "壬己", "壬甲", "壬庚癸", "壬庚", "壬庚", "壬戊", "壬癸", "甲壬", "甲壬庚戊", "壬戊己", "壬甲"),
        "丁" to row("甲庚", "庚乙甲", "甲庚戊", "甲庚", "壬庚癸", "甲壬庚", "甲庚丙", "甲庚丙戊", "甲庚丙戊", "甲庚戊癸", "甲庚戊癸", "甲庚戊癸"),
        "戊" to row("丙甲癸", "丙甲癸", "甲丙癸", "甲丙癸", "壬甲丙", "癸丙甲", "丙癸甲", "丙癸", "甲丙癸", "甲丙", "丙甲", "丙甲"),
        "己" to row("丙庚甲戊", "甲丙癸", "丙癸甲", "癸丙", "癸丙", "癸丙", "丙癸", "丙癸辛", "甲丙癸", "丙甲戊", "丙甲戊", "丙甲戊"),
        "庚" to row("戊甲壬丙丁", "丁甲庚", "甲丁壬癸", "壬丙丁戊", "壬癸戊己", "丁甲", "丁甲乙", "丁甲丙", "甲壬", "丁丙", "丁甲丙", "丁甲丙"),
        "辛" to row("己壬庚", "壬甲", "壬甲丙", "壬甲癸", "壬己癸", "壬庚甲", "壬甲戊", "壬甲丁", "壬甲", "壬丙", "丙戊壬甲", "丙戊壬己"),
        "壬" to row("庚丙戊", "戊辛庚", "甲庚丙", "壬辛庚癸", "癸庚辛", "辛甲", "戊丁", "甲癸", "甲丙戊", "戊丙庚", "戊丙", "丙丁甲"),
        "癸" to row("辛丙庚", "庚辛乙", "丙辛甲", "辛庚", "庚辛癸", "庚辛癸", "丁", "辛丙", "辛甲癸壬", "庚辛戊丁", "庚辛戊丁", "丙丁庚辛"),
    ).mapValues { (dayStem, months) ->
        months.mapValues { (month, rule) ->
            val specialNote = when (dayStem + month) {
                "戊申" -> "戊土生申月，先取丙火暖土制金，次取癸润、甲疏；仍须结合原局旺衰复核"
                "甲戌" -> "木多先庚，土多可参甲；条件用神须结合原局"
                "庚申" -> "丁为先，甲为佐；无甲时可参乙"
                else -> "调候次序独立于扶抑，须检查原局是否已有、是否过旺"
            }
            rule.copy(note = specialNote)
        }
    }

    init {
        require(table.size == 10 && table.values.all { it.size == 12 }) { "调候规则必须完整覆盖 10×12" }
    }

    fun get(dayStem: String, monthBranch: String): TiaohouRule = table.getValue(dayStem).getValue(monthBranch)

    private fun row(vararg codes: String): Map<String, TiaohouRule> {
        require(codes.size == 12)
        return MONTHS.zip(codes).associate { (month, code) ->
            val stems = code.map(Char::toString)
            month to TiaohouRule(
                primary = stems.first(),
                secondary = stems.getOrNull(1).orEmpty(),
                third = stems.drop(2).joinToString("、"),
                note = "",
            )
        }
    }
}
