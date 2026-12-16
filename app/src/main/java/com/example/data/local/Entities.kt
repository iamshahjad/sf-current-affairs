package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ContentStatus

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val date: String,
    val category: String,
    val titleEn: String,
    val titleHi: String,
    val summaryPointsEn: String,
    val summaryPointsHi: String,
    val whyInNewsEn: String = "",
    val whyInNewsHi: String = "",
    val backgroundEn: String = "",
    val backgroundHi: String = "",
    val detailedNotesEn: String = "",
    val detailedNotesHi: String = "",
    val importantFactsEn: String = "",
    val importantFactsHi: String = "",
    val staticGkEn: String = "",
    val staticGkHi: String = "",
    val personalities: String = "",
    val locations: String = "",
    val relatedSchemes: String = "",
    val examTags: String = "UPSC,BPSC,SSC",
    val sourceName: String,
    val sourceUrl: String,
    val isAiGenerated: Boolean = false,
    val verificationStatus: String = "VERIFIED",
    val isRead: Boolean = false,
    val lastReadAt: Long = 0L,
    val isBookmarked: Boolean = false,
    val status: String = ContentStatus.PUBLISHED,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun bulletsEn(): List<String> =
        summaryPointsEn.split("\n").map { it.trim().removePrefix("•").trim() }.filter { it.isNotEmpty() }

    fun bulletsHi(): List<String> =
        summaryPointsHi.split("\n").map { it.trim().removePrefix("•").trim() }.filter { it.isNotEmpty() }

    fun examTagList(): List<String> =
        examTags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "mcqs")
data class McqEntity(
    @PrimaryKey val id: String,
    val articleId: String? = null,
    val date: String,
    val category: String,
    val topic: String = "Current Affairs",
    val examTags: String = "UPSC,BPSC,SSC",
    val difficulty: String = "MEDIUM",
    val isPyq: Boolean = false,
    val pyqYear: String = "",
    val questionEn: String,
    val questionHi: String,
    val optionAEn: String,
    val optionAHi: String,
    val optionBEn: String,
    val optionBHi: String,
    val optionCEn: String,
    val optionCHi: String,
    val optionDEn: String,
    val optionDHi: String,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
    val whyOthersIncorrectEn: String = "",
    val whyOthersIncorrectHi: String = "",
    val sourceReference: String = "Verified Source",
    val selectedIndex: Int? = null,
    val timesAttempted: Int = 0,
    val timesWrong: Int = 0,
    val lastAttemptedAt: Long = 0L,
    val nextReviewAt: Long = 0L,
    val isBookmarked: Boolean = false,
    val isAiGenerated: Boolean = false,
    val status: String = ContentStatus.PUBLISHED
)

@Entity(tableName = "one_liners")
data class OneLinerEntity(
    @PrimaryKey val id: String,
    val date: String,
    val category: String,
    val examTags: String = "BPSC,SSC,Railway",
    val textEn: String,
    val textHi: String,
    val isBookmarked: Boolean = false,
    val status: String = ContentStatus.PUBLISHED
)

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val testType: String, // DAILY_MINI, WEEKLY, MONTHLY, FULL_LENGTH, SUBJECT_WISE, PYQ
    val examTag: String,
    val durationMinutes: Int,
    val positiveMarks: Float = 2.0f,
    val negativeMarks: Float = 0.66f,
    val questionIdsCsv: String,
    val isPremium: Boolean = false
)

@Entity(tableName = "mock_test_results")
data class MockTestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val testId: String,
    val testTitle: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val scoreObtained: Float,
    val maxScore: Float,
    val accuracyPercent: Int,
    val timeTakenSeconds: Int,
    val topicSummary: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "monthly_magazines")
data class MonthlyMagazineEntity(
    @PrimaryKey val id: String,
    val monthLabel: String,
    val titleEn: String,
    val titleHi: String,
    val highlightsEn: String,
    val highlightsHi: String,
    val timelineItems: String,
    val articleCount: Int,
    val mcqCount: Int,
    val isPremium: Boolean = false,
    val localPdfPathEn: String? = null,
    val localPdfPathHi: String? = null
)

@Entity(tableName = "bihar_special_notes")
data class BiharSpecialNoteEntity(
    @PrimaryKey val id: String,
    val section: String, // Schemes, Budget, Economic Survey, Geography, History, Culture, Economy, Polity, Districts, Personalities
    val titleEn: String,
    val titleHi: String,
    val contentEn: String,
    val contentHi: String,
    val examFocus: String = "BPSC, BSSC, Bihar Police, STET",
    val isBookmarked: Boolean = false
)

@Entity(tableName = "user_notes")
data class UserNoteEntity(
    @PrimaryKey val id: String,
    val articleId: String? = null,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis()
)
