package com.example

import com.example.data.local.SampleContentSeeder
import com.example.data.local.SampleExamAndBiharSeeder
import com.example.data.model.ContentStatus
import com.example.data.model.NewsCategory
import com.example.data.model.TargetExam
import com.example.data.preferences.UserPreferences
import com.example.data.remote.FeedRemoteDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `backend base fallback and feed url resolution work without local env file`() {
        assertEquals(
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main",
            BuildConfig.SF_BACKEND_BASE
        )
        assertEquals(
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main",
            UserPreferences.DEFAULT_BACKEND_BASE
        )
        assertEquals(
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main/daily_feed.json",
            UserPreferences.DEFAULT_FEED_URL
        )

        val remote = FeedRemoteDataSource()
        assertEquals(
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main/daily_feed.json",
            remote.resolveFeedUrl("https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main")
        )
        assertEquals(
            "https://custom.example.com/feed.json",
            remote.resolveFeedUrl("https://custom.example.com/feed.json")
        )
        assertEquals(
            "https://api.example.com/api/v1/feed",
            remote.resolveFeedUrl("https://api.example.com/api/v1/feed")
        )
    }

    @Test
    fun `preloaded sample data covers bilingual articles mcqs one-liners mock tests and bihar notes`() {
        val articles = SampleContentSeeder.initialArticles()
        val mcqs = SampleExamAndBiharSeeder.initialMcqs()
        val oneLiners = SampleExamAndBiharSeeder.initialOneLiners()
        val mockTests = SampleExamAndBiharSeeder.initialMockTests()
        val magazines = SampleExamAndBiharSeeder.initialMonthlyMagazines()
        val biharNotes = SampleExamAndBiharSeeder.initialBiharNotes()

        assertTrue(articles.count { it.status == ContentStatus.PUBLISHED } >= 6)
        assertTrue(articles.any { it.status == ContentStatus.PENDING_REVIEW })
        assertTrue(mcqs.count { it.status == ContentStatus.PUBLISHED } >= 6)
        assertTrue(oneLiners.count { it.status == ContentStatus.PUBLISHED } >= 6)
        assertTrue(mockTests.size >= 4)
        assertTrue(magazines.size >= 3)
        assertTrue(biharNotes.size >= 5)

        articles.forEach { article ->
            assertTrue(article.titleEn.isNotBlank())
            assertTrue(article.titleHi.isNotBlank())
            assertTrue(article.bulletsEn().isNotEmpty())
            assertTrue(article.bulletsHi().isNotEmpty())
            assertTrue(article.sourceUrl.startsWith("https://"))
        }

        mcqs.forEach { mcq ->
            assertTrue(mcq.correctIndex in 0..3)
            assertTrue(mcq.explanationEn.isNotBlank())
            assertTrue(mcq.explanationHi.isNotBlank())
        }
    }

    @Test
    fun `json feed parser parses articles mcqs and one liners into pending review entities`() {
        val remote = FeedRemoteDataSource()
        val json = """
            {
              "generated_at": "2026-12-16T06:00:00Z",
              "articles": [
                {
                  "id": "gh_001",
                  "date": "2026-12-16",
                  "category": "ECONOMY",
                  "title_en": "RBI Repo Rate Held Steady",
                  "title_hi": "आरबीआई ने रेपो रेट स्थिर रखा",
                  "summary_points_en": ["Point A", "Point B"],
                  "summary_points_hi": ["बिंदु A", "बिंदु B"],
                  "detailed_notes_en": "MPC Note",
                  "detailed_notes_hi": "एमपीसी नोट",
                  "source_name": "RBI",
                  "source_url": "https://www.rbi.org.in/"
                }
              ],
              "mcqs": [
                {
                  "id": "gh_mcq_001",
                  "article_id": "gh_001",
                  "date": "2026-12-16",
                  "category": "ECONOMY",
                  "question_en": "Which body sets the repo rate in India?",
                  "question_hi": "भारत में रेपो रेट कौन तय करता है?",
                  "options_en": ["SEBI", "RBI MPC", "NITI Aayog", "NABARD"],
                  "options_hi": ["सेबी", "आरबीआई एमपीसी", "नीति आयोग", "नाबार्ड"],
                  "correct_index": 1,
                  "explanation_en": "RBI Monetary Policy Committee decides the policy repo rate.",
                  "explanation_hi": "आरबीआई की मौद्रिक नीति समिति रेपो रेट तय करती है।"
                }
              ],
              "one_liners": [
                {
                  "id": "gh_ol_001",
                  "date": "2026-12-16",
                  "category": "ECONOMY",
                  "text_en": "RBI MPC kept the policy repo rate unchanged.",
                  "text_hi": "आरबीआई एमपीसी ने नीतिगत रेपो दर को अपरिवर्तित रखा।"
                }
              ]
            }
        """.trimIndent()

        val payload = remote.parseRawJson(json).getOrThrow()
        assertEquals(1, payload.articles.size)
        assertEquals(1, payload.mcqs.size)
        assertEquals(1, payload.oneLiners.size)

        val artEntity = payload.articles.first().toEntity()
        assertEquals("gh_001", artEntity.id)
        assertEquals(ContentStatus.PENDING_REVIEW, artEntity.status)
        assertEquals(listOf("Point A", "Point B"), artEntity.bulletsEn())

        val mcqEntity = payload.mcqs.first().toEntity()
        assertNotNull(mcqEntity)
        assertEquals(1, mcqEntity!!.correctIndex)
        assertEquals("RBI MPC", mcqEntity.optionBEn)

        val olEntity = payload.oneLiners.first().toEntity()
        assertEquals(ContentStatus.PENDING_REVIEW, olEntity.status)
    }

    @Test
    fun `categories and target exams cover full competitive exam matrix`() {
        assertEquals(16, NewsCategory.entries.size)
        assertEquals(10, TargetExam.entries.size)
        assertEquals(NewsCategory.STATE_GK, NewsCategory.fromKey("STATE_GK"))
        assertEquals(NewsCategory.SCIENCE_TECH, NewsCategory.fromKey("science_tech"))
        assertEquals(NewsCategory.ENVIRONMENT, NewsCategory.fromKey("Environment and Ecology"))
        assertFalse(NewsCategory.STATE_GK.titleHi.isBlank())
        assertTrue(TargetExam.entries.any { it == TargetExam.BPSC })
        assertTrue(TargetExam.entries.any { it == TargetExam.UPSC })
    }
}
