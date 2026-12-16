package com.example

import android.app.Application
import com.example.data.CurrentAffairsRepository
import com.example.data.ai.GeminiExamRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.util.AudioBriefingPlayer
import com.example.util.NotificationHelper
import com.example.worker.DailySyncWorker

class SfCurrentAffairsApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val preferencesRepository: AppPreferencesRepository by lazy { AppPreferencesRepository(this) }
    val repository: CurrentAffairsRepository by lazy {
        CurrentAffairsRepository(database, preferencesRepository)
    }
    val geminiRepository: GeminiExamRepository by lazy { GeminiExamRepository() }
    val audioPlayer: AudioBriefingPlayer by lazy { AudioBriefingPlayer(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        DailySyncWorker.schedule(this, enabled = true)
    }
}
