package com.example.huangli.domain.calculator

import com.example.huangli.domain.model.ElectionRequest
import com.example.huangli.domain.model.ElectionResult

interface ElectionCalculator {
    suspend fun calculate(request: ElectionRequest, onProgress: (Int, Int) -> Unit = { _, _ -> }): ElectionResult
}
