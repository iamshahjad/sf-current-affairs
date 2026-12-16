package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.data.model.LanguageMode
import com.example.data.model.TargetExam
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sf_ca_prefs")

enum class FontScalePreset(val label: String, val shortLabel: String, val multiplier: Float) {
    NORMAL("Normal 100%", "100%", 1.0f),
    LARGE("Large 115%", "115%", 1.15f),
    EXTRA_LARGE("Extra Large 130%", "130%", 1.30f);

    fun stepUp(): FontScalePreset = when (this) {
        NORMAL -> LARGE
        LARGE -> EXTRA_LARGE
        EXTRA_LARGE -> EXTRA_LARGE
    }

    fun stepDown(): FontScalePreset = when (this) {
        NORMAL -> NORMAL
        LARGE -> NORMAL
        EXTRA_LARGE -> LARGE
    }
}

data class UserPreferences(
    val languageMode: LanguageMode = LanguageMode.BOTH,
    val showHindiOneLiners: Boolean = true,
    val targetExam: TargetExam = TargetExam.BPSC,
    val darkModeEnabled: Boolean = false,
    val fontScalePreset: FontScalePreset = FontScalePreset.NORMAL,
    val backgroundSyncEnabled: Boolean = true,
    val notifDailyCa: Boolean = true,
    val notifDailyQuiz: Boolean = true,
    val notifMonthlyPdf: Boolean = true,
    val notifRevision: Boolean = true,
    val feedUrl: String = DEFAULT_FEED_URL,
    val lastSyncedTimestamp: Long = 0L,
    val lastSyncSummary: String = "Preloaded offline study pack ready",
    val studyStreak: Int = 1,
    val lastActiveDate: String = "",
    val adminPin: String = DEFAULT_ADMIN_PIN,
    val isPremiumUnlocked: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userName: String = "",
    val userContact: String = "",
    val loginMethod: String = ""
) {
    companion object {
        const val FALLBACK_BACKEND_BASE =
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main"

        val DEFAULT_BACKEND_BASE: String =
            BuildConfig.SF_BACKEND_BASE.trim().ifEmpty { FALLBACK_BACKEND_BASE }

        val DEFAULT_FEED_URL: String =
            "${DEFAULT_BACKEND_BASE.trimEnd('/')}/daily_feed.json"

        const val DEFAULT_ADMIN_PIN = "1234"
    }
}

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val SHOW_HINDI_ONE_LINERS = booleanPreferencesKey("show_hindi_one_liners")
        val TARGET_EXAM = stringPreferencesKey("target_exam")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FONT_SCALE = stringPreferencesKey("font_scale_preset")
        val BACKGROUND_SYNC = booleanPreferencesKey("background_sync")
        val NOTIF_DAILY_CA = booleanPreferencesKey("notif_daily_ca")
        val NOTIF_DAILY_QUIZ = booleanPreferencesKey("notif_daily_quiz")
        val NOTIF_MONTHLY_PDF = booleanPreferencesKey("notif_monthly_pdf")
        val NOTIF_REVISION = booleanPreferencesKey("notif_revision")
        val FEED_URL = stringPreferencesKey("feed_url")
        val LAST_SYNCED_TS = longPreferencesKey("last_synced_ts")
        val LAST_SYNC_SUMMARY = stringPreferencesKey("last_sync_summary")
        val STUDY_STREAK = intPreferencesKey("study_streak")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_CONTACT = stringPreferencesKey("user_contact")
        val LOGIN_METHOD = stringPreferencesKey("login_method")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val langMode = runCatching {
            LanguageMode.valueOf(prefs[Keys.LANGUAGE_MODE] ?: LanguageMode.BOTH.name)
        }.getOrDefault(LanguageMode.BOTH)

        val exam = runCatching {
            TargetExam.valueOf(prefs[Keys.TARGET_EXAM] ?: TargetExam.BPSC.name)
        }.getOrDefault(TargetExam.BPSC)

        val fontScale = runCatching {
            FontScalePreset.valueOf(prefs[Keys.FONT_SCALE] ?: FontScalePreset.NORMAL.name)
        }.getOrDefault(FontScalePreset.NORMAL)

        UserPreferences(
            languageMode = langMode,
            showHindiOneLiners = prefs[Keys.SHOW_HINDI_ONE_LINERS] ?: true,
            targetExam = exam,
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: false,
            fontScalePreset = fontScale,
            backgroundSyncEnabled = prefs[Keys.BACKGROUND_SYNC] ?: true,
            notifDailyCa = prefs[Keys.NOTIF_DAILY_CA] ?: true,
            notifDailyQuiz = prefs[Keys.NOTIF_DAILY_QUIZ] ?: true,
            notifMonthlyPdf = prefs[Keys.NOTIF_MONTHLY_PDF] ?: true,
            notifRevision = prefs[Keys.NOTIF_REVISION] ?: true,
            feedUrl = prefs[Keys.FEED_URL] ?: UserPreferences.DEFAULT_FEED_URL,
            lastSyncedTimestamp = prefs[Keys.LAST_SYNCED_TS] ?: 0L,
            lastSyncSummary = prefs[Keys.LAST_SYNC_SUMMARY] ?: "Preloaded offline study pack ready",
            studyStreak = prefs[Keys.STUDY_STREAK] ?: 1,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE] ?: "",
            adminPin = prefs[Keys.ADMIN_PIN] ?: UserPreferences.DEFAULT_ADMIN_PIN,
            isPremiumUnlocked = prefs[Keys.IS_PREMIUM] ?: false,
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "",
            userContact = prefs[Keys.USER_CONTACT] ?: "",
            loginMethod = prefs[Keys.LOGIN_METHOD] ?: ""
        )
    }

    suspend fun setLanguageMode(mode: LanguageMode) {
        context.dataStore.edit { it[Keys.LANGUAGE_MODE] = mode.name }
    }

    suspend fun setShowHindiOneLiners(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HINDI_ONE_LINERS] = show }
    }

    suspend fun setTargetExam(exam: TargetExam) {
        context.dataStore.edit { it[Keys.TARGET_EXAM] = exam.name }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setFontScalePreset(preset: FontScalePreset) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = preset.name }
    }

    suspend fun loginStudent(name: String, contact: String, method: String) {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = true
            it[Keys.USER_NAME] = name.trim()
            it[Keys.USER_CONTACT] = contact.trim()
            it[Keys.LOGIN_METHOD] = method.trim().uppercase()
        }
    }

    suspend fun logoutStudent() {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun setBackgroundSync(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACKGROUND_SYNC] = enabled }
    }

    suspend fun updateNotificationPref(key: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (key) {
                "daily_ca" -> prefs[Keys.NOTIF_DAILY_CA] = enabled
                "daily_quiz" -> prefs[Keys.NOTIF_DAILY_QUIZ] = enabled
                "monthly_pdf" -> prefs[Keys.NOTIF_MONTHLY_PDF] = enabled
                "revision" -> prefs[Keys.NOTIF_REVISION] = enabled
            }
        }
    }

    suspend fun setFeedUrl(url: String) {
        val cleaned = url.trim().ifEmpty { UserPreferences.DEFAULT_FEED_URL }
        context.dataStore.edit { it[Keys.FEED_URL] = cleaned }
    }

    suspend fun updateSyncStatus(timestamp: Long, summary: String) {
        context.dataStore.edit {
            it[Keys.LAST_SYNCED_TS] = timestamp
            it[Keys.LAST_SYNC_SUMMARY] = summary
        }
    }

    suspend fun setAdminPin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            context.dataStore.edit { it[Keys.ADMIN_PIN] = newPin }
        }
    }

    suspend fun setPremiumUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.IS_PREMIUM] = unlocked }
    }

    suspend fun recordDailyActivity() {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val todayStr = formatter.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = formatter.format(cal.time)

        context.dataStore.edit { prefs ->
            val lastActive = prefs[Keys.LAST_ACTIVE_DATE] ?: ""
            val currentStreak = prefs[Keys.STUDY_STREAK] ?: 0
            when (lastActive) {
                todayStr -> if (currentStreak == 0) prefs[Keys.STUDY_STREAK] = 1
                yesterdayStr -> {
                    prefs[Keys.STUDY_STREAK] = currentStreak + 1
                    prefs[Keys.LAST_ACTIVE_DATE] = todayStr
                }
                else -> {
                    prefs[Keys.STUDY_STREAK] = 1
                    prefs[Keys.LAST_ACTIVE_DATE] = todayStr
                }
            }
        }
    }
}
