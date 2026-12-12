package com.example.huangli.domain.calculator

import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.model.HourShenshaResult

interface HourShenshaRuleEngine {
    fun evaluate(facts: CalendarFacts): HourShenshaResult
}
