package com.example.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.SfCurrentAffairsApp
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class DailySyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? SfCurrentAffairsApp ?: return Result.success()
        val prefs = app.preferencesRepository.preferences.first()
        if (!prefs.backgroundSyncEnabled) return Result.success()

        val syncResult = app.repository.syncFromUrl(prefs.feedUrl)
        syncResult.onSuccess { report ->
            if (report.totalInserted > 0 && prefs.notifDailyCa) {
                NotificationHelper.showPublishedNotification(
                    context = applicationContext,
                    title = "Daily Current Affairs Synced",
                    body = "${report.totalInserted} new study items queued for review/sync."
                )
            }
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "sf_ca_daily_sync"

        fun schedule(context: Context, enabled: Boolean) {
            val manager = WorkManager.getInstance(context)
            if (!enabled) {
                manager.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<DailySyncWorker>(2, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            manager.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
