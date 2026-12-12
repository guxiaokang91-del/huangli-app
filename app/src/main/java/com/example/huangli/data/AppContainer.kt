package com.example.huangli.data

import android.content.Context
import com.example.huangli.data.local.AppLockRepository
import com.example.huangli.data.local.DailyRecordsRepository
import com.example.huangli.data.local.ElectionFavoritesRepository
import com.example.huangli.data.local.PersonalizationRepository
import com.example.huangli.data.real.CalculatedAlmanacRepository
import com.example.huangli.data.real.TraditionalHourShenshaRuleEngine
import com.example.huangli.data.real.TymeBaziCalculator
import com.example.huangli.data.real.TymeCalendarCalculator
import com.example.huangli.data.real.TymeYijiRuleEngine
import com.example.huangli.data.real.election.TraditionalElectionCalculator
import com.example.huangli.data.remote.BackendRepository
import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.domain.calculator.ElectionCalculator
import com.example.huangli.domain.repository.AlmanacRepository

object AppContainer {
    @Volatile
    private var preferences: PersonalizationRepository? = null
    @Volatile
    private var dailyRecords: DailyRecordsRepository? = null
    @Volatile
    private var electionFavorites: ElectionFavoritesRepository? = null
    @Volatile
    private var appLock: AppLockRepository? = null
    @Volatile
    private var backend: BackendRepository? = null

    val almanacRepository: AlmanacRepository by lazy {
        CalculatedAlmanacRepository(
            calendarCalculator = TymeCalendarCalculator(),
            yijiRuleEngine = TymeYijiRuleEngine(),
            hourShenshaRuleEngine = TraditionalHourShenshaRuleEngine(),
        )
    }

    val baziCalculator: BaziCalculator by lazy { TymeBaziCalculator() }
    val electionCalculator: ElectionCalculator by lazy { TraditionalElectionCalculator() }

    fun personalizationRepository(context: Context): PersonalizationRepository =
        preferences ?: synchronized(this) {
            preferences ?: PersonalizationRepository(context.applicationContext).also { preferences = it }
        }

    fun dailyRecordsRepository(context: Context): DailyRecordsRepository =
        dailyRecords ?: synchronized(this) {
            dailyRecords ?: DailyRecordsRepository(context.applicationContext).also { dailyRecords = it }
        }

    fun electionFavoritesRepository(context: Context): ElectionFavoritesRepository =
        electionFavorites ?: synchronized(this) {
            electionFavorites ?: ElectionFavoritesRepository(context.applicationContext).also { electionFavorites = it }
        }

    fun appLockRepository(context: Context): AppLockRepository =
        appLock ?: synchronized(this) {
            appLock ?: AppLockRepository(context.applicationContext).also { appLock = it }
        }

    fun backendRepository(context: Context): BackendRepository =
        backend ?: synchronized(this) {
            backend ?: BackendRepository(
                context.applicationContext,
                personalizationRepository(context),
                dailyRecordsRepository(context),
                electionFavoritesRepository(context),
            ).also { backend = it }
        }
}
