package com.example.huangli.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.huangli.data.AppContainer
import com.example.huangli.domain.model.AlmanacDay
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.repository.AlmanacRepository
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HuangliUiState(
    val selectedDate: LocalDate = LocalDate.now(CHINA_ZONE),
    val visibleMonth: YearMonth = YearMonth.from(selectedDate),
    val selectedDay: AlmanacDay? = null,
    val monthDays: List<AlmanacDaySummary> = emptyList(),
    val isLoading: Boolean = true,
    val isMonthLoading: Boolean = false,
    val errorMessage: String? = null,
)

class HuangliViewModel(
    private val repository: AlmanacRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HuangliUiState())
    val uiState: StateFlow<HuangliUiState> = _uiState.asStateFlow()

    private var dayJob: Job? = null
    private var monthJob: Job? = null
    private var prefetchJob: Job? = null
    private val dayResults = mutableMapOf<LocalDate, AlmanacDay>()
    private val monthResults = mutableMapOf<YearMonth, List<AlmanacDaySummary>>()

    init {
        // 今日详情优先；完成后再计算月历，避免两个冷启动任务争用 CPU。
        val today = _uiState.value.selectedDate
        loadDay(today) { loadMonth(YearMonth.from(today)) }
    }

    fun selectDate(date: LocalDate) {
        val newMonth = YearMonth.from(date)
        val monthChanged = newMonth != _uiState.value.visibleMonth
        val cachedDay = dayResults[date]
        val cachedMonth = monthResults[newMonth]
        val needsMonth = cachedMonth == null
        _uiState.update {
            it.copy(
                selectedDate = date,
                visibleMonth = newMonth,
                selectedDay = cachedDay,
                monthDays = if (monthChanged) cachedMonth.orEmpty() else it.monthDays,
                isLoading = cachedDay == null,
                isMonthLoading = needsMonth && (monthChanged || it.monthDays.isEmpty()),
                errorMessage = null,
            )
        }
        loadDay(date) {
            if (needsMonth && _uiState.value.visibleMonth == newMonth) loadMonth(newMonth)
        }
    }

    fun previousDay() = selectDate(_uiState.value.selectedDate.minusDays(1))

    fun nextDay() = selectDate(_uiState.value.selectedDate.plusDays(1))

    fun goToToday() = selectDate(LocalDate.now(CHINA_ZONE))

    fun changeMonth(month: YearMonth) {
        val cached = monthResults[month]
        _uiState.update {
            it.copy(
                visibleMonth = month,
                monthDays = cached.orEmpty(),
                isMonthLoading = cached == null,
                errorMessage = null,
            )
        }
        loadMonth(month)
    }

    private fun loadDay(date: LocalDate, onFinished: () -> Unit = {}) {
        dayResults[date]?.let { day ->
            if (_uiState.value.selectedDate == date) {
                _uiState.update { it.copy(selectedDay = day, isLoading = false, errorMessage = null) }
                onFinished()
            }
            return
        }
        dayJob?.cancel()
        dayJob = viewModelScope.launch {
            try {
                val day = repository.getDay(date)
                dayResults[date] = day
                if (_uiState.value.selectedDate == date) {
                    _uiState.update {
                        it.copy(selectedDay = day, isLoading = false, errorMessage = null)
                    }
                    onFinished()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (_uiState.value.selectedDate == date) {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "黄历数据加载失败")
                    }
                    onFinished()
                }
            }
        }
    }

    private fun loadMonth(month: YearMonth) {
        monthJob?.cancel()
        monthResults[month]?.let { days ->
            if (_uiState.value.visibleMonth == month) {
                _uiState.update { it.copy(monthDays = days, isMonthLoading = false) }
            }
            prefetchAround(month)
            return
        }
        monthJob = viewModelScope.launch {
            try {
                val days = repository.getMonth(month)
                monthResults[month] = days
                if (_uiState.value.visibleMonth == month) {
                    _uiState.update { it.copy(monthDays = days, isMonthLoading = false) }
                    prefetchAround(month)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (_uiState.value.visibleMonth == month) {
                    _uiState.update {
                        it.copy(isMonthLoading = false, errorMessage = error.message ?: "月历数据加载失败")
                    }
                }
            }
        }
    }

    private fun prefetchAround(month: YearMonth) {
        prefetchJob?.cancel()
        prefetchJob = viewModelScope.launch {
            try {
                monthResults.putAll(prefetchAdjacentMonths(repository, month))
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // 预取失败不影响当前月，真正切换过去时会正常重试。
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HuangliViewModel(
                    repository = AppContainer.almanacRepository,
                )
            }
        }
    }
}

/** 相邻月只进入缓存，不修改当前页面，也不覆盖当前月份的错误状态。 */
internal suspend fun prefetchAdjacentMonths(
    repository: AlmanacRepository,
    month: YearMonth,
): Map<YearMonth, List<AlmanacDaySummary>> = coroutineScope {
    listOf(month.minusMonths(1), month.plusMonths(1)).map { adjacent ->
        async { adjacent to repository.getMonth(adjacent) }
    }.awaitAll().toMap()
}

private val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")
