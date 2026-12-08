package com.companion.assist.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.companion.assist.data.local.CachedData
import com.companion.assist.data.local.CompanionDatabase
import com.companion.assist.data.remote.BrawlApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BrawlSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val snapshot = BrawlApi().fetchSnapshot()
            val dao = CompanionDatabase.get(applicationContext).dao()
            dao.putCache(CachedData("brawlers", snapshot.brawlersJson, snapshot.fetchedAt))
            dao.putCache(CachedData("maps", snapshot.mapsJson, snapshot.fetchedAt))
            dao.putCache(CachedData("gamemodes", snapshot.modesJson, snapshot.fetchedAt))
            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }
}
