package com.example.huangli.domain.repository

import com.example.huangli.domain.model.AlmanacDay
import com.example.huangli.domain.model.AlmanacDaySummary
import java.time.LocalDate
import java.time.YearMonth

/**
 * 黄历数据边界。后续可由真实历法算法、本地数据库或网络数据源实现。
 */
interface AlmanacRepository {
    suspend fun getDay(date: LocalDate): AlmanacDay

    suspend fun getMonth(month: YearMonth): List<AlmanacDaySummary>
}
