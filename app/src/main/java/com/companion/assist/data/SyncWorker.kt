package com.companion.assist.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val store = SettingsStore(applicationContext)
            val settings = store.settings.first()
            if (settings.playerTag.isBlank() || settings.apiToken.isBlank()) return Result.success()
            BattleLogSync(BrawlApiClient(), store).sync(settings)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
