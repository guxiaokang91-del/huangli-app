package com.example.huangli.ui.election

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huangli.domain.calculator.ElectionCalculator
import com.example.huangli.domain.model.ElectionRequest
import com.example.huangli.domain.model.ElectionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ElectionUiState(
    val result: ElectionResult? = null,
    val loading: Boolean = false,
    val completed: Int = 0,
    val total: Int = 0,
    val error: String? = null,
)

class ElectionViewModel(private val calculator: ElectionCalculator) : ViewModel() {
    private val state = MutableStateFlow(ElectionUiState())
    val uiState = state.asStateFlow()
    private var job: Job? = null
    @Volatile private var generation = 0

    fun clear() {
        generation++
        job?.cancel()
        state.value = ElectionUiState()
    }

    fun search(request: ElectionRequest) {
        clear()
        val token = generation
        state.value = ElectionUiState(loading = true)
        job = viewModelScope.launch {
            try {
                val result = calculator.calculate(request) { done, total ->
                    if (token == generation) state.update { it.copy(completed = done, total = total) }
                }
                if (token == generation) state.update { it.copy(result = result, loading = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (token == generation) state.value = ElectionUiState(error = error.message ?: "择日失败，请重新筛选")
            }
        }
    }
}
