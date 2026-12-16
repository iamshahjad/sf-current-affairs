package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ContentStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query("SELECT * FROM articles WHERE status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC, createdAt DESC")
    fun getPublishedArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE status IN ('${ContentStatus.PENDING_REVIEW}', '${ContentStatus.UNDER_REVIEW}', '${ContentStatus.NEEDS_CORRECTION}') ORDER BY date DESC, createdAt DESC")
    fun getPendingArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isBookmarked = 1 AND status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC")
    fun getBookmarkedArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT DISTINCT date FROM articles WHERE status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC")
    fun getPublishedDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<ArticleEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(article: ArticleEntity)

    @Update
    suspend fun updateArticle(article: ArticleEntity)

    @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmark(id: String, bookmarked: Boolean)

    @Query("UPDATE articles SET isRead = 1, lastReadAt = :readAt WHERE id = :id")
    suspend fun markAsRead(id: String, readAt: Long)

    @Query("UPDATE articles SET status = :status, verificationStatus = :verification WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, verification: String = "VERIFIED")

    @Query("DELETE FROM articles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun countAll(): Int
}

@Dao
interface McqDao {
    @Query("SELECT * FROM mcqs WHERE status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC, id ASC")
    fun getPublishedMcqs(): Flow<List<McqEntity>>

    @Query("SELECT * FROM mcqs WHERE status IN ('${ContentStatus.PENDING_REVIEW}', '${ContentStatus.UNDER_REVIEW}', '${ContentStatus.NEEDS_CORRECTION}') ORDER BY date DESC, id ASC")
    fun getPendingMcqs(): Flow<List<McqEntity>>

    @Query("SELECT * FROM mcqs WHERE isBookmarked = 1 AND status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC")
    fun getBookmarkedMcqs(): Flow<List<McqEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<McqEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mcq: McqEntity)

    @Update
    suspend fun updateMcq(mcq: McqEntity)

    @Query(
        """
        UPDATE mcqs
        SET selectedIndex = :selectedIndex,
            timesAttempted = timesAttempted + 1,
            timesWrong = timesWrong + CASE WHEN :isCorrect = 0 THEN 1 ELSE 0 END,
            lastAttemptedAt = :now,
            nextReviewAt = :nextReviewAt
        WHERE id = :id
        """
    )
    suspend fun recordAttempt(
        id: String,
        selectedIndex: Int,
        isCorrect: Boolean,
        now: Long,
        nextReviewAt: Long
    )

    @Query("UPDATE mcqs SET selectedIndex = NULL WHERE status = '${ContentStatus.PUBLISHED}'")
    suspend fun resetAllAnswers()

    @Query("UPDATE mcqs SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmark(id: String, bookmarked: Boolean)

    @Query("DELETE FROM mcqs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM mcqs")
    suspend fun countAll(): Int
}

@Dao
interface OneLinerDao {
    @Query("SELECT * FROM one_liners WHERE status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC, id ASC")
    fun getPublishedOneLiners(): Flow<List<OneLinerEntity>>

    @Query("SELECT * FROM one_liners WHERE status IN ('${ContentStatus.PENDING_REVIEW}', '${ContentStatus.UNDER_REVIEW}', '${ContentStatus.NEEDS_CORRECTION}') ORDER BY date DESC, id ASC")
    fun getPendingOneLiners(): Flow<List<OneLinerEntity>>

    @Query("SELECT * FROM one_liners WHERE isBookmarked = 1 AND status = '${ContentStatus.PUBLISHED}' ORDER BY date DESC")
    fun getBookmarkedOneLiners(): Flow<List<OneLinerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<OneLinerEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: OneLinerEntity)

    @Update
    suspend fun updateOneLiner(item: OneLinerEntity)

    @Query("UPDATE one_liners SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmark(id: String, bookmarked: Boolean)

    @Query("DELETE FROM one_liners WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM one_liners")
    suspend fun countAll(): Int
}

@Dao
interface MockTestDao {
    @Query("SELECT * FROM mock_tests ORDER BY testType ASC, id ASC")
    fun getAllTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_test_results ORDER BY completedAt DESC")
    fun getAllResults(): Flow<List<MockTestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTestsIgnore(tests: List<MockTestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: MockTestResultEntity)

    @Query("SELECT COUNT(*) FROM mock_tests")
    suspend fun countTests(): Int
}

@Dao
interface MonthlyMagazineDao {
    @Query("SELECT * FROM monthly_magazines ORDER BY id DESC")
    fun getAllMagazines(): Flow<List<MonthlyMagazineEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<MonthlyMagazineEntity>)

    @Query("UPDATE monthly_magazines SET localPdfPathEn = :path WHERE id = :id")
    suspend fun setLocalPdfEn(id: String, path: String)

    @Query("UPDATE monthly_magazines SET localPdfPathHi = :path WHERE id = :id")
    suspend fun setLocalPdfHi(id: String, path: String)

    @Query("SELECT COUNT(*) FROM monthly_magazines")
    suspend fun countAll(): Int
}

@Dao
interface BiharSpecialDao {
    @Query("SELECT * FROM bihar_special_notes ORDER BY section ASC, id ASC")
    fun getAllNotes(): Flow<List<BiharSpecialNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(notes: List<BiharSpecialNoteEntity>)

    @Query("UPDATE bihar_special_notes SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmark(id: String, bookmarked: Boolean)

    @Query("SELECT COUNT(*) FROM bihar_special_notes")
    suspend fun countAll(): Int
}

@Dao
interface UserNoteDao {
    @Query("SELECT * FROM user_notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<UserNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: UserNoteEntity)

    @Query("DELETE FROM user_notes WHERE id = :id")
    suspend fun deleteById(id: String)
}
