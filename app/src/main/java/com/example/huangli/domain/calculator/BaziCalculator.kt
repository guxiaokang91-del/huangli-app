package com.example.huangli.domain.calculator

import com.example.huangli.domain.model.BaziChart
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.DecadeFortunePeriod
import com.example.huangli.domain.model.AnnualFortune
import com.example.huangli.domain.model.FortuneSelectionChart

/** 八字排盘计算入口。 */
interface BaziCalculator {
    fun calculate(request: BaziRequest): BaziChart

    fun calculateFortuneSelection(
        chart: BaziChart,
        decade: DecadeFortunePeriod,
        annual: AnnualFortune,
        monthIndex: Int,
        dayIndex: Int,
    ): FortuneSelectionChart
}
