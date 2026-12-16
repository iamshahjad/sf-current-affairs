package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.ArticleEntity
import com.example.data.local.BiharSpecialNoteEntity
import com.example.data.local.McqEntity
import com.example.data.local.MockTestEntity
import com.example.data.local.MockTestResultEntity
import com.example.data.local.MonthlyMagazineEntity
import com.example.data.local.OneLinerEntity
import com.example.data.local.SampleContentSeeder
import com.example.data.local.SampleExamAndBiharSeeder
import com.example.data.local.UserNoteEntity
import com.example.data.model.ContentStatus
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.remote.FeedPayloadDto
import com.example.data.remote.FeedRemoteDataSource
import kotlinx.coroutines.flow.Flow

data class SyncReport(
    val newArticles: Int,
    val newMcqs: Int,
    val newOneLiners: Int,
    val skippedDuplicates: Int
) {
    val totalInserted: Int get() = newArticles + newMcqs + newOneLiners
}

class CurrentAffairsRepository(
    private val db: AppDatabase,
    private val prefs: AppPreferencesRepository,
    private val remote: FeedRemoteDataSource = FeedRemoteDataSource()
) {
    private val articleDao = db.articleDao()
    private val mcqDao = db.mcqDao()
    private val oneLinerDao = db.oneLinerDao()
    private val mockTestDao = db.mockTestDao()
    private val magazineDao = db.monthlyMagazineDao()
    private val biharDao = db.biharSpecialDao()
    private val userNoteDao = db.userNoteDao()

    val publishedArticles: Flow<List<ArticleEntity>> = articleDao.getPublishedArticles()
    val pendingArticles: Flow<List<ArticleEntity>> = articleDao.getPendingArticles()
    val bookmarkedArticles: Flow<List<ArticleEntity>> = articleDao.getBookmarkedArticles()
    val publishedDates: Flow<List<String>> = articleDao.getPublishedDates()

    val publishedMcqs: Flow<List<McqEntity>> = mcqDao.getPublishedMcqs()
    val pendingMcqs: Flow<List<McqEntity>> = mcqDao.getPendingMcqs()
    val bookmarkedMcqs: Flow<List<McqEntity>> = mcqDao.getBookmarkedMcqs()

    val publishedOneLiners: Flow<List<OneLinerEntity>> = oneLinerDao.getPublishedOneLiners()
    val pendingOneLiners: Flow<List<OneLinerEntity>> = oneLinerDao.getPendingOneLiners()
    val bookmarkedOneLiners: Flow<List<OneLinerEntity>> = oneLinerDao.getBookmarkedOneLiners()

    val mockTests: Flow<List<MockTestEntity>> = mockTestDao.getAllTests()
    val mockTestResults: Flow<List<MockTestResultEntity>> = mockTestDao.getAllResults()
    val monthlyMagazines: Flow<List<MonthlyMagazineEntity>> = magazineDao.getAllMagazines()
    val biharNotes: Flow<List<BiharSpecialNoteEntity>> = biharDao.getAllNotes()
    val userNotes: Flow<List<UserNoteEntity>> = userNoteDao.getAllNotes()

    suspend fun ensurePreloadedData() {
        if (articleDao.countAll() == 0) {
            articleDao.insertAllIgnore(SampleContentSeeder.initialArticles())
        }
        if (mcqDao.countAll() == 0) {
            mcqDao.insertAllIgnore(SampleExamAndBiharSeeder.initialMcqs())
        }
        if (oneLinerDao.countAll() == 0) {
            oneLinerDao.insertAllIgnore(SampleExamAndBiharSeeder.initialOneLiners())
        }
        if (mockTestDao.countTests() == 0) {
            mockTestDao.insertTestsIgnore(SampleExamAndBiharSeeder.initialMockTests())
        }
        if (magazineDao.countAll() == 0) {
            magazineDao.insertAllIgnore(SampleExamAndBiharSeeder.initialMonthlyMagazines())
        }
        if (biharDao.countAll() == 0) {
            biharDao.insertAllIgnore(SampleExamAndBiharSeeder.initialBiharNotes())
        }
        prefs.recordDailyActivity()
    }

    suspend fun syncFromUrl(url: String): Result<SyncReport> {
        val result = remote.fetchFeed(url)
        return result.map { payload ->
            val report = ingestPayload(payload, defaultStatus = ContentStatus.PENDING_REVIEW)
            val summary = if (report.totalInserted > 0) {
                "Added ${report.totalInserted} items to Review Queue (${report.skippedDuplicates} duplicates skipped)"
            } else {
                "Up to date (${report.skippedDuplicates} duplicates skipped)"
            }
            prefs.updateSyncStatus(System.currentTimeMillis(), summary)
            report
        }
    }

    suspend fun importJsonPayload(json: String): Result<SyncReport> {
        val result = remote.parseRawJson(json)
        return result.map { payload ->
            val report = ingestPayload(payload, defaultStatus = ContentStatus.PENDING_REVIEW)
            val summary = "Imported ${report.totalInserted} items (${report.skippedDuplicates} duplicates skipped)"
            prefs.updateSyncStatus(System.currentTimeMillis(), summary)
            report
        }
    }

    suspend fun ingestPayload(
        payload: FeedPayloadDto,
        defaultStatus: String = ContentStatus.PENDING_REVIEW
    ): SyncReport {
        val articleEntities = payload.articles.map { it.toEntity(defaultStatus) }
        val mcqEntities = payload.mcqs.mapNotNull { it.toEntity(defaultStatus) }
        val oneLinerEntities = payload.oneLiners.map { it.toEntity(defaultStatus) }

        val artResults = articleDao.insertAllIgnore(articleEntities)
        val mcqResults = mcqDao.insertAllIgnore(mcqEntities)
        val olResults = oneLinerDao.insertAllIgnore(oneLinerEntities)

        val insertedArticles = artResults.count { it != -1L }
        val insertedMcqs = mcqResults.count { it != -1L }
        val insertedOneLiners = olResults.count { it != -1L }

        val totalInput = articleEntities.size + mcqEntities.size + oneLinerEntities.size
        val totalInserted = insertedArticles + insertedMcqs + insertedOneLiners

        return SyncReport(
            newArticles = insertedArticles,
            newMcqs = insertedMcqs,
            newOneLiners = insertedOneLiners,
            skippedDuplicates = (totalInput - totalInserted).coerceAtLeast(0)
        )
    }

    suspend fun savePendingAiBundle(
        article: ArticleEntity,
        mcqs: List<McqEntity>,
        oneLiner: OneLinerEntity
    ) {
        articleDao.upsert(article.copy(status = ContentStatus.PENDING_REVIEW, isAiGenerated = true))
        mcqs.forEach { mcqDao.upsert(it.copy(status = ContentStatus.PENDING_REVIEW, isAiGenerated = true)) }
        oneLinerDao.upsert(oneLiner.copy(status = ContentStatus.PENDING_REVIEW))
    }

    suspend fun markArticleRead(articleId: String) {
        articleDao.markAsRead(articleId, System.currentTimeMillis())
    }

    suspend fun toggleArticleBookmark(article: ArticleEntity) {
        articleDao.setBookmark(article.id, !article.isBookmarked)
    }

    suspend fun toggleMcqBookmark(mcq: McqEntity) {
        mcqDao.setBookmark(mcq.id, !mcq.isBookmarked)
    }

    suspend fun toggleOneLinerBookmark(item: OneLinerEntity) {
        oneLinerDao.setBookmark(item.id, !item.isBookmarked)
    }

    suspend fun toggleBiharNoteBookmark(note: BiharSpecialNoteEntity) {
        biharDao.setBookmark(note.id, !note.isBookmarked)
    }

    suspend fun submitMcqAnswer(mcq: McqEntity, selectedIndex: Int) {
        val now = System.currentTimeMillis()
        val isCorrect = selectedIndex == mcq.correctIndex
        val oneDayMs = 24L * 60L * 60L * 1000L
        // Spaced repetition schedule: wrong -> +1 day; 1st correct -> +7d; 2nd -> +15d; 3rd+ -> +30d
        val nextReviewAt = when {
            !isCorrect -> now + oneDayMs
            mcq.timesAttempted == 0 -> now + 7L * oneDayMs
            mcq.timesAttempted == 1 -> now + 15L * oneDayMs
            else -> now + 30L * oneDayMs
        }
        mcqDao.recordAttempt(
            id = mcq.id,
            selectedIndex = selectedIndex,
            isCorrect = isCorrect,
            now = now,
            nextReviewAt = nextReviewAt
        )
    }

    suspend fun resetQuizProgress() {
        mcqDao.resetAllAnswers()
    }

    suspend fun saveMockTestResult(result: MockTestResultEntity) {
        mockTestDao.insertResult(result)
    }

    suspend fun saveMagazinePdfPath(magazineId: String, path: String, hindi: Boolean) {
        if (hindi) magazineDao.setLocalPdfHi(magazineId, path)
        else magazineDao.setLocalPdfEn(magazineId, path)
    }

    suspend fun saveUserNote(note: UserNoteEntity) {
        userNoteDao.upsert(note)
    }

    suspend fun deleteUserNote(id: String) {
        userNoteDao.deleteById(id)
    }

    // Admin Review Actions
    suspend fun updateAndApproveArticle(article: ArticleEntity) {
        articleDao.updateArticle(
            article.copy(
                status = ContentStatus.PUBLISHED,
                verificationStatus = "ADMIN_VERIFIED"
            )
        )
    }

    suspend fun rejectArticle(id: String) {
        articleDao.deleteById(id)
    }

    suspend fun updateAndApproveMcq(mcq: McqEntity) {
        mcqDao.updateMcq(mcq.copy(status = ContentStatus.PUBLISHED))
    }

    suspend fun rejectMcq(id: String) {
        mcqDao.deleteById(id)
    }

    suspend fun updateAndApproveOneLiner(item: OneLinerEntity) {
        oneLinerDao.updateOneLiner(item.copy(status = ContentStatus.PUBLISHED))
    }

    suspend fun rejectOneLiner(id: String) {
        oneLinerDao.deleteById(id)
    }
}
