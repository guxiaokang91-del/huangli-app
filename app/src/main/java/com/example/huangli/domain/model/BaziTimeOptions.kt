package com.example.huangli.domain.model

data class BaziHourOption(val label: String, val range: String)

object BaziTimeOptions {
    val hours = listOf(
        BaziHourOption("子时", "23:00–00:59"),
        BaziHourOption("丑时", "01:00–02:59"),
        BaziHourOption("寅时", "03:00–04:59"),
        BaziHourOption("卯时", "05:00–06:59"),
        BaziHourOption("辰时", "07:00–08:59"),
        BaziHourOption("巳时", "09:00–10:59"),
        BaziHourOption("午时", "11:00–12:59"),
        BaziHourOption("未时", "13:00–14:59"),
        BaziHourOption("申时", "15:00–16:59"),
        BaziHourOption("酉时", "17:00–18:59"),
        BaziHourOption("戌时", "19:00–20:59"),
        BaziHourOption("亥时", "21:00–22:59"),
    )

    fun indexForHourOfDay(hour: Int): Int {
        require(hour in 0..23)
        return if (hour == 23) 0 else (hour + 1) / 2
    }
}
