package com.example.huangli.backup

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.huangli.data.AppContainer
import com.example.huangli.data.remote.BackendException
import java.net.HttpURLConnection
import kotlinx.coroutines.runBlocking

class CloudBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : Worker(appContext, workerParams) {
    override fun doWork(): Result = runBlocking {
        val repository = AppContainer.backendRepository(applicationContext)
        if (!repository.state.value.isLoggedIn) return@runBlocking Result.success()
        try {
            repository.backupNow(SOURCE_AUTO)
            Result.success()
        } catch (error: BackendException) {
            when {
                error.statusCode == HttpURLConnection.HTTP_UNAUTHORIZED -> Result.failure()
                error.statusCode in 400..499 -> Result.failure()
                else -> Result.retry()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private companion object {
        const val SOURCE_AUTO = "AUTO"
    }
}

