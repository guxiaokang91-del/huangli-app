package com.example.huangli.domain.calculator

import com.example.huangli.domain.model.CalendarFacts
import com.example.huangli.domain.model.YijiResult

interface YijiRuleEngine {
    fun evaluate(facts: CalendarFacts): YijiResult
}
