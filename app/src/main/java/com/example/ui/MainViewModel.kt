package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SfCurrentAffairsApp
import com.example.data.CurrentAffairsRepository
import com.example.data.ai.GeminiExamRepository
import com.example.data.ai.GeneratedDraftBundle
import com.example.data.local.AppDatabase
import com.example.data.local.ArticleEntity
import com.example.data.local.BiharSpecialNoteEntity
import com.example.data.local.McqEntity
import com.example.data.local.MockTestEntity
import com.example.data.local.MockTestResultEntity
import com.example.data.local.MonthlyMagazineEntity
import com.example.data.local.OneLinerEntity
import com.example.data.local.UserNoteEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.LanguageMode
import com.example.data.model.MainTab
import com.example.data.model.NewsCategory
import com.example.data.model.TargetExam
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.FontScalePreset
import com.example.data.preferences.UserPreferences
import com.example.util.AudioBriefingPlayer
import com.example.util.AudioPlayerState
import com.example.util.NetworkMonitor
import com.example.util.NotificationHelper
import com.example.util.OfflinePdfGenerator
import com.example.worker.DailySyncWorker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PracticeSubTab(val label: String) {
    DAILY_MCQ("Daily Quiz"),
    MOCK_TEST("Mock Tests"),
    SMART_REVISION("Revision")
}

enum class StudySubTab(val label: String) {
    BIHAR_SPECIAL("Bihar GK"),
    ONE_LINERS("One-Liners"),
    MONTHLY_PDF("Monthly PDF"),
    AUDIO("Audio")
}

enum class ProfileDestination {
    MENU,
    BOOKMARKS,
    ADMIN_PANEL
}

enum class PracticeFilterMode(val label: String) {
    ALL("All"),
    DAILY_10("Daily 10"),
    DAILY_20("Daily 20"),
    DAILY_50("Daily 50"),
    EXAM_WISE("My Exam"),
    PYQ("PYQs"),
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Streaming(val text: String) : AiTaskState
    data class Success(val message: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class ActiveMockSession(
    val test: MockTestEntity,
    val questions: List<McqEntity>,
    val currentIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val markedForReview: Set<String> = emptySet(),
    val remainingSeconds: Int,
    val elapsedSeconds: Int = 0
)

data class MainUiState(
    val selectedTab: MainTab = MainTab.HOME,
    val practiceSubTab: PracticeSubTab = PracticeSubTab.DAILY_MCQ,
    val studySubTab: StudySubTab = StudySubTab.BIHAR_SPECIAL,
    val profileDestination: ProfileDestination = ProfileDestination.MENU,
    val searchQuery: String = "",
    val selectedDate: String? = null,
    val selectedCategory: NewsCategory? = null,
    val practiceFilter: PracticeFilterMode = PracticeFilterMode.ALL,
    val openedArticleId: String? = null,
    val availableDates: List<String> = emptyList(),
    val publishedArticles: List<ArticleEntity> = emptyList(),
    val publishedMcqs: List<McqEntity> = emptyList(),
    val publishedOneLiners: List<OneLinerEntity> = emptyList(),
    val bookmarkedArticles: List<ArticleEntity> = emptyList(),
    val bookmarkedMcqs: List<McqEntity> = emptyList(),
    val bookmarkedOneLiners: List<OneLinerEntity> = emptyList(),
    val pendingArticles: List<ArticleEntity> = emptyList(),
    val pendingMcqs: List<McqEntity> = emptyList(),
    val pendingOneLiners: List<OneLinerEntity> = emptyList(),
    val mockTests: List<MockTestEntity> = emptyList(),
    val mockResults: List<MockTestResultEntity> = emptyList(),
    val monthlyMagazines: List<MonthlyMagazineEntity> = emptyList(),
    val biharNotes: List<BiharSpecialNoteEntity> = emptyList(),
    val userNotes: List<UserNoteEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val isAuthLoaded: Boolean = false,
    val audioState: AudioPlayerState = AudioPlayerState(),
    val activeMockSession: ActiveMockSession? = null,
    val latestMockResult: MockTestResultEntity? = null,
    val activeScorecard: ScorecardSession? = null,
    val aiTutorState: AiTaskState = AiTaskState.Idle,
    val aiAdminState: AiTaskState = AiTaskState.Idle,
    val lastQualityReport: String? = null,
    val isOnline: Boolean = false,
    val isSyncing: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val snackbarMessage: String? = null
) {
    val languageMode: LanguageMode get() = preferences.languageMode
    val showHindiOneLiners: Boolean get() = preferences.showHindiOneLiners

    val openedArticle: ArticleEntity?
        get() = openedArticleId?.let { id -> publishedArticles.firstOrNull { it.id == id } }

    val totalPendingCount: Int
        get() = pendingArticles.size + pendingMcqs.size + pendingOneLiners.size

    val totalBookmarkCount: Int
        get() = bookmarkedArticles.size + bookmarkedMcqs.size + bookmarkedOneLiners.size

    val totalAttemptedMcqs: Int
        get() = publishedMcqs.sumOf { it.timesAttempted }

    val overallAccuracyPercent: Int
        get() {
            val attempted = publishedMcqs.count { it.timesAttempted > 0 }
            if (attempted == 0) return 0
            val wrongCount = publishedMcqs.count { it.timesWrong > 0 }
            return (((attempted - wrongCount).coerceAtLeast(0)) * 100) / attempted
        }

    val readProgressPercent: Int
        get() {
            if (publishedArticles.isEmpty()) return 0
            val readCount = publishedArticles.count { it.isRead }
            return (readCount * 100) / publishedArticles.size
        }

    val continueReadingArticle: ArticleEntity?
        get() = publishedArticles
            .filter { it.isRead }
            .maxByOrNull { it.lastReadAt }
            ?: publishedArticles.firstOrNull()

    val examRecommendedArticles: List<ArticleEntity>
        get() {
            val tag = preferences.targetExam.tag
            val matching = publishedArticles.filter { it.examTags.contains(tag, ignoreCase = true) }
            return matching.ifEmpty { publishedArticles }
        }

    val filteredArticles: List<ArticleEntity>
        get() = publishedArticles.filter { article ->
            val dateMatch = selectedDate == null || article.date == selectedDate
            val catMatch = selectedCategory == null ||
                article.category.equals(selectedCategory.name, ignoreCase = true)
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                article.titleEn.contains(q, ignoreCase = true) ||
                article.titleHi.contains(q, ignoreCase = true) ||
                article.summaryPointsEn.contains(q, ignoreCase = true) ||
                article.examTags.contains(q, ignoreCase = true)
            dateMatch && catMatch && queryMatch
        }

    val filteredMcqs: List<McqEntity>
        get() {
            val catFiltered = publishedMcqs.filter { mcq ->
                val catMatch = selectedCategory == null ||
                    mcq.category.equals(selectedCategory.name, ignoreCase = true)
                val q = searchQuery.trim()
                val queryMatch = q.isEmpty() ||
                    mcq.questionEn.contains(q, ignoreCase = true) ||
                    mcq.questionHi.contains(q, ignoreCase = true) ||
                    mcq.topic.contains(q, ignoreCase = true)
                catMatch && queryMatch
            }
            return when (practiceFilter) {
                PracticeFilterMode.ALL -> catFiltered
                PracticeFilterMode.DAILY_10 -> catFiltered.take(10)
                PracticeFilterMode.DAILY_20 -> catFiltered.take(20)
                PracticeFilterMode.DAILY_50 -> catFiltered.take(50)
                PracticeFilterMode.EXAM_WISE -> catFiltered.filter {
                    it.examTags.contains(preferences.targetExam.tag, ignoreCase = true)
                }.ifEmpty { catFiltered }
                PracticeFilterMode.PYQ -> catFiltered.filter { it.isPyq }
                PracticeFilterMode.EASY -> catFiltered.filter { it.difficulty == DifficultyLevel.EASY.name }
                PracticeFilterMode.MEDIUM -> catFiltered.filter { it.difficulty == DifficultyLevel.MEDIUM.name }
                PracticeFilterMode.HARD -> catFiltered.filter { it.difficulty == DifficultyLevel.HARD.name }
            }
        }

    val filteredOneLiners: List<OneLinerEntity>
        get() = publishedOneLiners.filter { item ->
            val catMatch = selectedCategory == null ||
                item.category.equals(selectedCategory.name, ignoreCase = true)
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                item.textEn.contains(q, ignoreCase = true) ||
                item.textHi.contains(q, ignoreCase = true)
            catMatch && queryMatch
        }

    val mcqAnsweredCount: Int get() = filteredMcqs.count { it.selectedIndex != null }
    val mcqCorrectCount: Int get() = filteredMcqs.count { it.selectedIndex != null && it.selectedIndex == it.correctIndex }

    val wrongMcqsForRevision: List<McqEntity>
        get() = publishedMcqs.filter { it.timesWrong > 0 }

    val dueForSpacedRepetition: List<McqEntity>
        get() {
            val now = System.currentTimeMillis()
            return publishedMcqs.filter { it.nextReviewAt in 1L..now || it.timesWrong > 0 }
        }

    val weakTopics: List<Pair<String, Int>>
        get() = publishedMcqs
            .filter { it.timesWrong > 0 }
            .groupBy { it.topic }
            .mapValues { (_, list) -> list.sumOf { it.timesWrong } }
            .toList()
            .sortedByDescending { it.second }
}

private data class SessionUiData(
    val selectedTab: MainTab = MainTab.HOME,
    val practiceSubTab: PracticeSubTab = PracticeSubTab.DAILY_MCQ,
    val studySubTab: StudySubTab = StudySubTab.BIHAR_SPECIAL,
    val profileDestination: ProfileDestination = ProfileDestination.MENU,
    val searchQuery: String = "",
    val selectedDate: String? = null,
    val selectedCategory: NewsCategory? = null,
    val practiceFilter: PracticeFilterMode = PracticeFilterMode.ALL,
    val openedArticleId: String? = null,
    val activeMockSession: ActiveMockSession? = null,
    val latestMockResult: MockTestResultEntity? = null,
    val activeScorecard: ScorecardSession? = null,
    val aiTutorState: AiTaskState = AiTaskState.Idle,
    val aiAdminState: AiTaskState = AiTaskState.Idle,
    val lastQualityReport: String? = null,
    val isSyncing: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val snackbarMessage: String? = null
)

private data class CoreContentBundle(
    val articles: List<ArticleEntity>,
    val mcqs: List<McqEntity>,
    val oneLiners: List<OneLinerEntity>,
    val dates: List<String>,
    val bookmarkedArticles: List<ArticleEntity>,
    val bookmarkedMcqs: List<McqEntity>,
    val bookmarkedOneLiners: List<OneLinerEntity>
)

private data class ExtendedContentBundle(
    val pendingArticles: List<ArticleEntity>,
    val pendingMcqs: List<McqEntity>,
    val pendingOneLiners: List<OneLinerEntity>,
    val mockTests: List<MockTestEntity>,
    val mockResults: List<MockTestResultEntity>,
    val magazines: List<MonthlyMagazineEntity>,
    val biharNotes: List<BiharSpecialNoteEntity>,
    val userNotes: List<UserNoteEntity>
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val sfApp: SfCurrentAffairsApp? = application as? SfCurrentAffairsApp
    private val prefsRepo = sfApp?.preferencesRepository ?: AppPreferencesRepository(application)
    private val repository = sfApp?.repository ?: CurrentAffairsRepository(
        AppDatabase.getInstance(application),
        prefsRepo
    )
    private val geminiRepo = sfApp?.geminiRepository ?: GeminiExamRepository()
    private val audioPlayer = sfApp?.audioPlayer ?: AudioBriefingPlayer(application)
    private val networkMonitor = NetworkMonitor(application)

    private val session = MutableStateFlow(SessionUiData())
    private var tutorJob: Job? = null
    private var lastAutoSyncAtMs: Long = 0L
    private var lastObservedOnline: Boolean? = null
    private var dailyQuizStartTimeMs: Long = 0L

    private val coreContentFlow = combine(
        combine(
            repository.publishedArticles,
            repository.publishedMcqs,
            repository.publishedOneLiners,
            repository.publishedDates
        ) { a, m, o, d -> listOf(a, m, o, d) },
        combine(
            repository.bookmarkedArticles,
            repository.bookmarkedMcqs,
            repository.bookmarkedOneLiners
        ) { ba, bm, bo -> Triple(ba, bm, bo) }
    ) { coreList, bmTriple ->
        @Suppress("UNCHECKED_CAST")
        CoreContentBundle(
            articles = coreList[0] as List<ArticleEntity>,
            mcqs = coreList[1] as List<McqEntity>,
            oneLiners = coreList[2] as List<OneLinerEntity>,
            dates = coreList[3] as List<String>,
            bookmarkedArticles = bmTriple.first,
            bookmarkedMcqs = bmTriple.second,
            bookmarkedOneLiners = bmTriple.third
        )
    }

    private val extendedContentFlow = combine(
        combine(
            repository.pendingArticles,
            repository.pendingMcqs,
            repository.pendingOneLiners
        ) { pa, pm, po -> Triple(pa, pm, po) },
        combine(
            repository.mockTests,
            repository.mockTestResults,
            repository.monthlyMagazines,
            repository.biharNotes,
            repository.userNotes
        ) { mt, mr, mag, bn, un -> listOf(mt, mr, mag, bn, un) }
    ) { pendingTriple, studyList ->
        @Suppress("UNCHECKED_CAST")
        ExtendedContentBundle(
            pendingArticles = pendingTriple.first,
            pendingMcqs = pendingTriple.second,
            pendingOneLiners = pendingTriple.third,
            mockTests = studyList[0] as List<MockTestEntity>,
            mockResults = studyList[1] as List<MockTestResultEntity>,
            magazines = studyList[2] as List<MonthlyMagazineEntity>,
            biharNotes = studyList[3] as List<BiharSpecialNoteEntity>,
            userNotes = studyList[4] as List<UserNoteEntity>
        )
    }

    private val loadedPreferencesFlow = prefsRepo.preferences
        .map<UserPreferences, UserPreferences?> { it }
        .onStart { emit(null) }

    val uiState: StateFlow<MainUiState> = combine(
        session,
        coreContentFlow,
        extendedContentFlow,
        combine(loadedPreferencesFlow, networkMonitor.isOnlineFlow, audioPlayer.state) { p, o, a ->
            Triple(p, o, a)
        }
    ) { sess, core, ext, (prefs, online, audio) ->
        MainUiState(
            selectedTab = sess.selectedTab,
            practiceSubTab = sess.practiceSubTab,
            studySubTab = sess.studySubTab,
            profileDestination = sess.profileDestination,
            searchQuery = sess.searchQuery,
            selectedDate = sess.selectedDate,
            selectedCategory = sess.selectedCategory,
            practiceFilter = sess.practiceFilter,
            openedArticleId = sess.openedArticleId,
            availableDates = core.dates,
            publishedArticles = core.articles,
            publishedMcqs = core.mcqs,
            publishedOneLiners = core.oneLiners,
            bookmarkedArticles = core.bookmarkedArticles,
            bookmarkedMcqs = core.bookmarkedMcqs,
            bookmarkedOneLiners = core.bookmarkedOneLiners,
            pendingArticles = ext.pendingArticles,
            pendingMcqs = ext.pendingMcqs,
            pendingOneLiners = ext.pendingOneLiners,
            mockTests = ext.mockTests,
            mockResults = ext.mockResults,
            monthlyMagazines = ext.magazines,
            biharNotes = ext.biharNotes,
            userNotes = ext.userNotes,
            preferences = prefs ?: UserPreferences(),
            isAuthLoaded = prefs != null,
            audioState = audio,
            activeMockSession = sess.activeMockSession,
            latestMockResult = sess.latestMockResult,
            activeScorecard = sess.activeScorecard,
            aiTutorState = sess.aiTutorState,
            aiAdminState = sess.aiAdminState,
            lastQualityReport = sess.lastQualityReport,
            isOnline = online,
            isSyncing = sess.isSyncing,
            isAdminUnlocked = sess.isAdminUnlocked,
            snackbarMessage = sess.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isAuthLoaded = false)
    )

    init {
        viewModelScope.launch {
            repository.ensurePreloadedData()
        }
        viewModelScope.launch {
            networkMonitor.isOnlineFlow.collect { online ->
                val cameBackOnline = lastObservedOnline == false && online
                val firstOnline = lastObservedOnline == null && online
                lastObservedOnline = online
                if (cameBackOnline || firstOnline) {
                    triggerAutoSync(force = cameBackOnline)
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        session.update {
            it.copy(
                selectedTab = tab,
                openedArticleId = null,
                profileDestination = if (tab == MainTab.PROFILE) it.profileDestination else ProfileDestination.MENU
            )
        }
    }

    fun selectPracticeSubTab(subTab: PracticeSubTab) {
        session.update { it.copy(practiceSubTab = subTab) }
    }

    fun selectStudySubTab(subTab: StudySubTab) {
        session.update { it.copy(studySubTab = subTab) }
    }

    fun navigateProfile(dest: ProfileDestination) {
        session.update { it.copy(profileDestination = dest) }
    }

    fun setSearchQuery(query: String) {
        session.update { it.copy(searchQuery = query) }
    }

    fun selectDate(date: String?) {
        session.update { it.copy(selectedDate = date) }
    }

    fun selectCategory(category: NewsCategory?) {
        session.update {
            val next = if (it.selectedCategory == category) null else category
            it.copy(selectedCategory = next)
        }
    }

    fun selectPracticeFilter(mode: PracticeFilterMode) {
        session.update { it.copy(practiceFilter = mode) }
    }

    fun openArticleDetail(articleId: String?) {
        session.update {
            it.copy(
                openedArticleId = articleId,
                aiTutorState = AiTaskState.Idle
            )
        }
        if (articleId != null) {
            viewModelScope.launch { repository.markArticleRead(articleId) }
        }
    }

    fun setLanguageMode(mode: LanguageMode) {
        viewModelScope.launch { prefsRepo.setLanguageMode(mode) }
    }

    fun toggleShowHindiOneLiners() {
        viewModelScope.launch {
            prefsRepo.setShowHindiOneLiners(!uiState.value.showHindiOneLiners)
        }
    }

    fun setTargetExam(exam: TargetExam) {
        viewModelScope.launch {
            prefsRepo.setTargetExam(exam)
            session.update { it.copy(snackbarMessage = "Personalized for ${exam.label}") }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setFontScalePreset(preset: FontScalePreset) {
        viewModelScope.launch { prefsRepo.setFontScalePreset(preset) }
    }

    fun stepFontSizeUp() {
        val next = uiState.value.preferences.fontScalePreset.stepUp()
        setFontScalePreset(next)
        showMessage("Reading size: ${next.label}")
    }

    fun stepFontSizeDown() {
        val next = uiState.value.preferences.fontScalePreset.stepDown()
        setFontScalePreset(next)
        showMessage("Reading size: ${next.label}")
    }

    fun loginStudent(name: String, contact: String, method: String) {
        viewModelScope.launch {
            prefsRepo.loginStudent(name, contact, method)
            session.update { it.copy(snackbarMessage = "Welcome, ${name.trim()}!") }
        }
    }

    fun logoutStudent() {
        viewModelScope.launch {
            prefsRepo.logoutStudent()
            session.update {
                it.copy(
                    isAdminUnlocked = false,
                    profileDestination = ProfileDestination.MENU,
                    selectedTab = MainTab.HOME,
                    activeScorecard = null
                )
            }
        }
    }

    fun setBackgroundSync(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBackgroundSync(enabled)
            DailySyncWorker.schedule(app, enabled)
            session.update {
                it.copy(snackbarMessage = if (enabled) "Background sync enabled" else "Background sync paused")
            }
        }
    }

    fun updateNotificationPref(key: String, enabled: Boolean) {
        viewModelScope.launch { prefsRepo.updateNotificationPref(key, enabled) }
    }

    fun setPremiumUnlocked(unlocked: Boolean) {
        viewModelScope.launch { prefsRepo.setPremiumUnlocked(unlocked) }
    }

    fun onAppResumed() {
        if (networkMonitor.isCurrentlyOnline()) {
            triggerAutoSync(force = false)
        }
    }

    private fun triggerAutoSync(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastAutoSyncAtMs < 15_000L) return
        if (session.value.isSyncing) return
        viewModelScope.launch {
            val prefs = prefsRepo.preferences.first()
            if (!prefs.backgroundSyncEnabled) return@launch
            lastAutoSyncAtMs = System.currentTimeMillis()
            syncInternal(feedUrl = prefs.feedUrl, isManual = false)
        }
    }

    fun syncLatest() {
        val currentUrl = uiState.value.preferences.feedUrl
        if (session.value.isSyncing) return
        viewModelScope.launch {
            syncInternal(feedUrl = currentUrl, isManual = true)
        }
    }

    private suspend fun syncInternal(feedUrl: String, isManual: Boolean) {
        if (session.value.isSyncing) return
        session.update { it.copy(isSyncing = true) }
        val result = repository.syncFromUrl(feedUrl)
        result.onSuccess { report ->
            val msg = when {
                report.totalInserted > 0 -> {
                    "Synced ${report.newArticles} news, ${report.newMcqs} MCQs, ${report.newOneLiners} one-liners"
                }
                isManual -> {
                    "Feed checked: all items cached (${report.skippedDuplicates} duplicates skipped)"
                }
                else -> null
            }
            session.update { it.copy(isSyncing = false, snackbarMessage = msg ?: it.snackbarMessage) }
        }.onFailure { err ->
            session.update {
                it.copy(
                    isSyncing = false,
                    snackbarMessage = if (isManual) {
                        "Offline mode active — ${err.localizedMessage ?: "feed unreachable"}"
                    } else {
                        it.snackbarMessage
                    }
                )
            }
        }
    }

    fun importJsonFeed(json: String) {
        viewModelScope.launch {
            repository.importJsonPayload(json).onSuccess { report ->
                session.update {
                    it.copy(snackbarMessage = "Imported ${report.totalInserted} items (${report.skippedDuplicates} duplicates skipped)")
                }
            }.onFailure { err ->
                session.update {
                    it.copy(snackbarMessage = "JSON Error: ${err.localizedMessage ?: "Invalid payload"}")
                }
            }
        }
    }

    fun updateFeedUrl(url: String) {
        viewModelScope.launch {
            prefsRepo.setFeedUrl(url)
            session.update { it.copy(snackbarMessage = "Feed URL saved") }
        }
    }

    // Bookmarks & Notes
    fun toggleArticleBookmark(article: ArticleEntity) {
        viewModelScope.launch { repository.toggleArticleBookmark(article) }
    }

    fun toggleMcqBookmark(mcq: McqEntity) {
        viewModelScope.launch { repository.toggleMcqBookmark(mcq) }
    }

    fun toggleOneLinerBookmark(item: OneLinerEntity) {
        viewModelScope.launch { repository.toggleOneLinerBookmark(item) }
    }

    fun toggleBiharNoteBookmark(note: BiharSpecialNoteEntity) {
        viewModelScope.launch { repository.toggleBiharNoteBookmark(note) }
    }

    fun saveUserNote(title: String, body: String, articleId: String? = null) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repository.saveUserNote(
                UserNoteEntity(
                    id = "note_${articleId ?: System.currentTimeMillis()}",
                    articleId = articleId,
                    title = title.ifBlank { "Study Note" },
                    body = body
                )
            )
            session.update { it.copy(snackbarMessage = "Personal note saved offline") }
        }
    }

    fun deleteUserNote(id: String) {
        viewModelScope.launch { repository.deleteUserNote(id) }
    }

    // Daily MCQ
    fun submitMcqAnswer(mcq: McqEntity, selectedIndex: Int) {
        if (dailyQuizStartTimeMs == 0L) {
            dailyQuizStartTimeMs = System.currentTimeMillis()
        }
        viewModelScope.launch { repository.submitMcqAnswer(mcq, selectedIndex) }
    }

    fun resetMcqProgress() {
        dailyQuizStartTimeMs = 0L
        viewModelScope.launch {
            repository.resetQuizProgress()
            session.update { it.copy(snackbarMessage = "Daily quiz selections cleared") }
        }
    }

    fun submitDailyQuiz() {
        val state = uiState.value
        val mcqs = state.filteredMcqs
        if (mcqs.isEmpty()) {
            showMessage("No questions available to submit")
            return
        }
        val userAnswers = mcqs.mapNotNull { q -> q.selectedIndex?.let { q.id to it } }.toMap()
        val elapsedSeconds = if (dailyQuizStartTimeMs > 0L) {
            ((System.currentTimeMillis() - dailyQuizStartTimeMs) / 1000L).toInt().coerceAtLeast(10)
        } else {
            (mcqs.size * 15).coerceAtLeast(15)
        }

        val scorecard = ScorecardCalculator.buildScorecardSession(
            testId = "daily_quiz_${state.practiceFilter.name.lowercase()}",
            testTitle = "Daily Quiz (${state.practiceFilter.label})",
            questions = mcqs,
            userAnswers = userAnswers,
            timeTakenSeconds = elapsedSeconds,
            positiveMarks = 2.0f,
            negativeMarks = 0.66f,
            sourceLabel = "Daily Quiz"
        )

        dailyQuizStartTimeMs = 0L
        viewModelScope.launch {
            repository.saveMockTestResult(scorecard.result)
            prefsRepo.recordDailyActivity()
        }

        session.update {
            it.copy(
                activeScorecard = scorecard,
                latestMockResult = scorecard.result
            )
        }
    }

    // Mock Test Simulator
    fun startMockTest(test: MockTestEntity) {
        val idSet = test.questionIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val pool = uiState.value.publishedMcqs
        val questions = idSet.mapNotNull { id -> pool.firstOrNull { it.id == id } }
            .ifEmpty { pool.take(5) }
        if (questions.isEmpty()) {
            showMessage("No questions available for this test")
            return
        }
        session.update {
            it.copy(
                selectedTab = MainTab.PRACTICE,
                practiceSubTab = PracticeSubTab.MOCK_TEST,
                latestMockResult = null,
                activeMockSession = ActiveMockSession(
                    test = test,
                    questions = questions,
                    remainingSeconds = test.durationMinutes * 60
                )
            )
        }
    }

    fun selectMockOption(questionId: String, optionIndex: Int) {
        session.update { curr ->
            val s = curr.activeMockSession ?: return@update curr
            curr.copy(activeMockSession = s.copy(answers = s.answers + (questionId to optionIndex)))
        }
    }

    fun clearMockOption(questionId: String) {
        session.update { curr ->
            val s = curr.activeMockSession ?: return@update curr
            curr.copy(activeMockSession = s.copy(answers = s.answers - questionId))
        }
    }

    fun toggleMarkForReview(questionId: String) {
        session.update { curr ->
            val s = curr.activeMockSession ?: return@update curr
            val updated = if (questionId in s.markedForReview) {
                s.markedForReview - questionId
            } else {
                s.markedForReview + questionId
            }
            curr.copy(activeMockSession = s.copy(markedForReview = updated))
        }
    }

    fun jumpToMockQuestion(index: Int) {
        session.update { curr ->
            val s = curr.activeMockSession ?: return@update curr
            curr.copy(
                activeMockSession = s.copy(
                    currentIndex = index.coerceIn(0, (s.questions.size - 1).coerceAtLeast(0))
                )
            )
        }
    }

    fun tickMockTimer() {
        val current = session.value.activeMockSession ?: return
        if (current.remainingSeconds <= 1) {
            submitActiveMockTest()
        } else {
            session.update { curr ->
                val s = curr.activeMockSession ?: return@update curr
                curr.copy(
                    activeMockSession = s.copy(
                        remainingSeconds = s.remainingSeconds - 1,
                        elapsedSeconds = s.elapsedSeconds + 1
                    )
                )
            }
        }
    }

    fun submitActiveMockTest() {
        val s = session.value.activeMockSession ?: return
        val scorecard = ScorecardCalculator.buildScorecardSession(
            testId = s.test.id,
            testTitle = s.test.title,
            questions = s.questions,
            userAnswers = s.answers,
            timeTakenSeconds = s.elapsedSeconds,
            positiveMarks = s.test.positiveMarks,
            negativeMarks = s.test.negativeMarks,
            sourceLabel = "${s.test.testType} • ${s.test.examTag}"
        )

        viewModelScope.launch {
            repository.saveMockTestResult(scorecard.result)
            s.questions.forEach { q ->
                s.answers[q.id]?.let { chosen ->
                    repository.submitMcqAnswer(q, chosen)
                }
            }
        }

        session.update {
            it.copy(
                activeMockSession = null,
                latestMockResult = scorecard.result,
                activeScorecard = scorecard
            )
        }
    }

    fun closeScorecard() {
        session.update { it.copy(activeScorecard = null) }
    }

    fun dismissMockResult() {
        session.update { it.copy(latestMockResult = null) }
    }

    // Audio & Offline PDF
    fun playArticleAudio(article: ArticleEntity, hindi: Boolean) {
        val script = if (hindi) {
            "${article.titleHi}. ${article.summaryPointsHi}. ${article.whyInNewsHi}"
        } else {
            "${article.titleEn}. ${article.summaryPointsEn}. ${article.whyInNewsEn}"
        }
        audioPlayer.playArticle(article.id, if (hindi) article.titleHi else article.titleEn, script, hindi)
    }

    fun downloadArticleAudio(article: ArticleEntity, hindi: Boolean) {
        val script = if (hindi) {
            "${article.titleHi}. ${article.summaryPointsHi}."
        } else {
            "${article.titleEn}. ${article.summaryPointsEn}."
        }
        audioPlayer.downloadOfflineAudio(article.id, script, hindi)
    }

    fun stopAudio() = audioPlayer.stop()
    fun setAudioSpeed(speed: Float) = audioPlayer.setSpeed(speed)

    fun downloadMagazinePdf(magazine: MonthlyMagazineEntity, hindi: Boolean) {
        viewModelScope.launch {
            val result = OfflinePdfGenerator.generateMagazinePdf(
                context = app,
                magazine = magazine,
                articles = uiState.value.publishedArticles,
                oneLiners = uiState.value.publishedOneLiners,
                hindi = hindi
            )
            result.onSuccess { file ->
                repository.saveMagazinePdfPath(magazine.id, file.absolutePath, hindi)
                session.update {
                    it.copy(
                        snackbarMessage = "${if (hindi) "Hindi" else "English"} PDF saved offline (${file.length() / 1024} KB)"
                    )
                }
            }.onFailure { err ->
                session.update {
                    it.copy(snackbarMessage = "PDF Error: ${err.localizedMessage ?: "Unable to write file"}")
                }
            }
        }
    }

    // Gemini AI Tutor (Firebase AI Logic)
    fun askAiExamTutor(contextSummary: String, question: String, preferHindi: Boolean) {
        tutorJob?.cancel()
        tutorJob = viewModelScope.launch {
            session.update { it.copy(aiTutorState = AiTaskState.Loading) }
            try {
                geminiRepo.streamExamTutorReply(contextSummary, question, preferHindi).collect { partial ->
                    session.update { it.copy(aiTutorState = AiTaskState.Streaming(partial)) }
                }
                val finalText = (session.value.aiTutorState as? AiTaskState.Streaming)?.text.orEmpty()
                if (finalText.isNotBlank()) {
                    session.update { it.copy(aiTutorState = AiTaskState.Success(finalText)) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                session.update {
                    it.copy(
                        aiTutorState = AiTaskState.Error(
                            e.localizedMessage ?: "AI Tutor request failed. Check network/App Check."
                        )
                    )
                }
            }
        }
    }

    fun resetAiTutor() {
        tutorJob?.cancel()
        session.update { it.copy(aiTutorState = AiTaskState.Idle) }
    }

    // Admin & Gemini AI Draft Pipeline (Always lands in PENDING_REVIEW)
    fun generateAiPendingDraft(topicOrNotes: String, sourceName: String, sourceUrl: String) {
        if (topicOrNotes.isBlank()) {
            showMessage("Enter a topic or press release excerpt first")
            return
        }
        viewModelScope.launch {
            session.update { it.copy(aiAdminState = AiTaskState.Loading) }
            val res = geminiRepo.generatePendingDraft(topicOrNotes, sourceName, sourceUrl)
            res.onSuccess { bundle: GeneratedDraftBundle ->
                repository.savePendingAiBundle(bundle.article, bundle.mcqs, bundle.oneLiner)
                session.update {
                    it.copy(
                        aiAdminState = AiTaskState.Success(
                            "AI Draft queued for Human Review! Warnings: ${bundle.verificationWarnings}"
                        ),
                        snackbarMessage = "AI Draft added to Pending Review Queue"
                    )
                }
            }.onFailure { err ->
                session.update {
                    it.copy(
                        aiAdminState = AiTaskState.Error(
                            err.localizedMessage ?: "AI Draft generation failed"
                        )
                    )
                }
            }
        }
    }

    fun runAiQualityAudit(article: ArticleEntity) {
        viewModelScope.launch {
            session.update { it.copy(lastQualityReport = "Running Gemini Quality Audit...") }
            geminiRepo.runDraftQualityCheck(article).onSuccess { report ->
                session.update { it.copy(lastQualityReport = report) }
            }.onFailure { err ->
                session.update {
                    it.copy(lastQualityReport = "Audit failed: ${err.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun clearQualityReport() {
        session.update { it.copy(lastQualityReport = null) }
    }

    fun verifyAdminPin(enteredPin: String): Boolean {
        val matches = enteredPin == uiState.value.preferences.adminPin
        if (matches) {
            session.update {
                it.copy(
                    isAdminUnlocked = true,
                    profileDestination = ProfileDestination.ADMIN_PANEL
                )
            }
        }
        return matches
    }

    fun lockAdminPanel() {
        session.update {
            it.copy(
                isAdminUnlocked = false,
                profileDestination = ProfileDestination.MENU
            )
        }
    }

    fun updateAdminPin(newPin: String) {
        viewModelScope.launch {
            prefsRepo.setAdminPin(newPin)
            session.update { it.copy(snackbarMessage = "Admin PIN updated") }
        }
    }

    fun approveArticle(article: ArticleEntity) {
        viewModelScope.launch {
            repository.updateAndApproveArticle(article)
            NotificationHelper.showPublishedNotification(
                context = app,
                title = "Published: ${article.titleEn}",
                body = "${article.sourceName} • Live on SF Current Affairs"
            )
            session.update { it.copy(snackbarMessage = "Article approved & published live") }
        }
    }

    fun rejectArticle(id: String) {
        viewModelScope.launch {
            repository.rejectArticle(id)
            session.update { it.copy(snackbarMessage = "Pending article rejected & removed") }
        }
    }

    fun approveMcq(mcq: McqEntity) {
        viewModelScope.launch {
            repository.updateAndApproveMcq(mcq)
            NotificationHelper.showPublishedNotification(
                context = app,
                title = "New Exam MCQ Published",
                body = mcq.questionEn
            )
            session.update { it.copy(snackbarMessage = "MCQ approved & published live") }
        }
    }

    fun rejectMcq(id: String) {
        viewModelScope.launch {
            repository.rejectMcq(id)
            session.update { it.copy(snackbarMessage = "Pending MCQ removed") }
        }
    }

    fun approveOneLiner(item: OneLinerEntity) {
        viewModelScope.launch {
            repository.updateAndApproveOneLiner(item)
            NotificationHelper.showPublishedNotification(
                context = app,
                title = "New One-Liner Published",
                body = item.textEn
            )
            session.update { it.copy(snackbarMessage = "One-Liner approved & published live") }
        }
    }

    fun rejectOneLiner(id: String) {
        viewModelScope.launch {
            repository.rejectOneLiner(id)
            session.update { it.copy(snackbarMessage = "Pending One-Liner removed") }
        }
    }

    fun showMessage(msg: String) {
        session.update { it.copy(snackbarMessage = msg) }
    }

    fun clearMessage() {
        session.update { it.copy(snackbarMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
