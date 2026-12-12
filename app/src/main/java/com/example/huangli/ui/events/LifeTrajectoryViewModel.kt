package com.example.huangli.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.huangli.data.local.EventAnalysisArchive
import com.example.huangli.data.real.events.LifeEventEngine
import com.example.huangli.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class LifeTrajectoryState(val life: LifeTrajectory? = null, val loading: Boolean = false, val progress: Int = 0, val total: Int = 0,
    val topic: EventTopic? = null, val months: Map<Int, List<EventPeriodAnalysis>> = emptyMap(), val monthlyLoading: Boolean = false, val error: String? = null)

class LifeTrajectoryViewModel(private val engine: LifeEventEngine, private val archive: EventAnalysisArchive) : ViewModel() {
    private val mutable = MutableStateFlow(LifeTrajectoryState())
    val state = mutable.asStateFlow()
    private var lifeJob: Job? = null
    private var monthJob: Job? = null
    @Volatile private var generation = 0
    fun reset(request: BaziRequest) {
        if (mutable.value.life?.request == request || mutable.value.loading) cancel()
        mutable.value = LifeTrajectoryState()
    }
    fun load(request: BaziRequest, topic: EventTopic) {
        if (mutable.value.life?.request == request && mutable.value.topic == topic) return
        cancel()
        val current = generation
        mutable.value = LifeTrajectoryState(loading = true, topic = topic)
        lifeJob = viewModelScope.launch {
            try {
                val life = engine.analyze(request, topics = setOf(topic)) { done, total -> if (current == generation) mutable.update { it.copy(progress = done, total = total) } }
                val saveError = withContext(Dispatchers.Default) {
                    try { archive.save(life); null } catch (e: CancellationException) { throw e } catch (_: Exception) { "结果已计算，但本地推导记录保存失败" }
                }
                ensureActive()
                mutable.value = LifeTrajectoryState(life = life, topic = topic, error = saveError)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.update { it.copy(loading = false, error = e.message ?: "分析失败") } }
        }
    }
    fun months(year: Int) {
        val life = mutable.value.life ?: return
        monthJob?.cancel()
        if (year in mutable.value.months) { mutable.update { it.copy(monthlyLoading = false) }; return }
        mutable.update { it.copy(monthlyLoading = true, error = null) }
        monthJob = viewModelScope.launch {
            try {
                val months = engine.months(life, year)
                val saveError = withContext(Dispatchers.Default) {
                    try { archive.saveMonths(life, year, months); null } catch (e: CancellationException) { throw e } catch (_: Exception) { "月度结果已计算，但本地推导记录保存失败" }
                }
                ensureActive()
                mutable.update { it.copy(months = it.months + (year to months), monthlyLoading = false, error = saveError) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.update { it.copy(monthlyLoading = false, error = e.message ?: "月度分析失败") } }
        }
    }
    fun cancel() { generation++; lifeJob?.cancel(); monthJob?.cancel(); mutable.update { it.copy(loading = false, monthlyLoading = false) } }
}
