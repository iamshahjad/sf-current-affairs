package com.example

import com.example.data.local.SampleContentSeeder
import com.example.data.local.SampleExamAndBiharSeeder
import com.example.data.model.ContentStatus
import com.example.data.model.NewsCategory
import com.example.data.model.TargetExam
import com.example.data.preferences.FontScalePreset
import com.example.data.preferences.UserPreferences
import com.example.data.remote.FeedRemoteDataSource
import com.example.ui.ScorecardCalculator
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
        assertNotNull(olEntity)
        assertEquals(ContentStatus.PENDING_REVIEW, olEntity!!.status)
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

    @Test
    fun `json feed parser supports updated_at news array and cache busted urls`() {
        val remote = FeedRemoteDataSource()
        val busted = remote.buildCacheBustedUrl(
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main/daily_feed.json",
            timestampMs = 1765890000L
        )
        assertEquals(
            "https://raw.githubusercontent.com/iamshahjad/sf-current-affairs/main/daily_feed.json?t=1765890000",
            busted
        )

        val json = """
            {
              "updated_at": "2026-12-16T08:00:00Z",
              "news": [
                {
                  "id": "news_101",
                  "date": "2026-12-16",
                  "category": "NATIONAL",
                  "title_en": "Digital Public Infrastructure Summit",
                  "title_hi": "डिजिटल पब्लिक इंफ्रास्ट्रक्चर शिखर सम्मेलन",
                  "summary_points_en": ["Point 1"],
                  "summary_points_hi": ["बिंदु 1"],
                  "source_name": "PIB",
                  "source_url": "https://pib.gov.in/",
                  "status": "PUBLISHED"
                }
              ],
              "mcqs": [],
              "one_liners": []
            }
        """.trimIndent()

        val payload = remote.parseRawJson(json).getOrThrow()
        assertEquals("2026-12-16T08:00:00Z", payload.resolvedUpdatedAt)
        val articles = payload.allArticles()
        assertEquals(1, articles.size)
        val entity = articles.first().toEntity()
        assertEquals("news_101", entity.id)
        assertEquals(ContentStatus.PUBLISHED, entity.status)
    }

    @Test
    fun `font scale presets and scorecard rank calculations behave accurately`() {
        assertEquals(1.0f, FontScalePreset.NORMAL.multiplier, 0.001f)
        assertEquals(1.15f, FontScalePreset.LARGE.multiplier, 0.001f)
        assertEquals(1.30f, FontScalePreset.EXTRA_LARGE.multiplier, 0.001f)
        assertEquals(FontScalePreset.LARGE, FontScalePreset.NORMAL.stepUp())
        assertEquals(FontScalePreset.EXTRA_LARGE, FontScalePreset.LARGE.stepUp())
        assertEquals(FontScalePreset.LARGE, FontScalePreset.EXTRA_LARGE.stepDown())

        val mcqs = SampleExamAndBiharSeeder.initialMcqs().take(4)
        val answers = mapOf(
            mcqs[0].id to mcqs[0].correctIndex,
            mcqs[1].id to mcqs[1].correctIndex,
            mcqs[2].id to ((mcqs[2].correctIndex + 1) % 4)
        )
        val scorecard = ScorecardCalculator.buildScorecardSession(
            testId = "test_rank",
            testTitle = "BPSC Mini Mock",
            questions = mcqs,
            userAnswers = answers,
            timeTakenSeconds = 90,
            positiveMarks = 2.0f,
            negativeMarks = 0.66f,
            sourceLabel = "Mock Test"
        )
        assertEquals(2, scorecard.result.correctCount)
        assertEquals(1, scorecard.result.incorrectCount)
        assertEquals(1, scorecard.result.unattemptedCount)
        assertEquals(3.34f, scorecard.result.scoreObtained, 0.01f)
        assertEquals(66, scorecard.result.accuracyPercent)
        assertTrue(scorecard.estimatedRank in 1..15000)
        assertTrue(scorecard.percentile in 1.0f..99.9f)
        assertTrue(scorecard.topicBreakdown.isNotEmpty())
        assertTrue(scorecard.rankBadgeText.contains("All-India Rank #"))
    }

    @Test
    fun `github actions workflow daily_feed json format parses all fields and categories cleanly`() {
        val remote = FeedRemoteDataSource()
        val workflowJson = """
            {
              "updated_at": "2026-12-16T09:30:00+05:30",
              "news": [
                {
                  "id": "a1b2c3d4e5f6",
                  "date": "2026-12-16",
                  "category": "Bihar CA",
                  "source": "Bihar News",
                  "exam_tags": ["UPSC", "BPSC", "SSC"],
                  "title_en": "Bihar Launches Digital Agriculture Mission",
                  "title_hi": "बिहार ने डिजिटल कृषि मिशन शुरू किया",
                  "bullets_en": ["Point 1", "Point 2", "Point 3"],
                  "bullets_hi": ["बिंदु 1", "बिंदु 2", "बिंदु 3"],
                  "static_gk_en": "Capital: Patna",
                  "static_gk_hi": "राजधानी: पटना"
                }
              ],
              "mcqs": [
                {
                  "id": "mcq_wf_1",
                  "date": "2026-12-16",
                  "category": "Science & Tech",
                  "difficulty": "MEDIUM",
                  "question_en": "Which agency launched the new weather satellite?",
                  "question_hi": "नया मौसम उपग्रह किस एजेंसी ने लॉन्च किया?",
                  "options_en": ["DRDO", "ISRO", "CSIR", "BARC"],
                  "options_hi": ["डीआरडीओ", "इसरो", "सीएसआईआर", "बार्क"],
                  "correct_index": 1,
                  "explanation_en": "ISRO launched the meteorological satellite.",
                  "explanation_hi": "इसरो ने मौसम उपग्रह लॉन्च किया।"
                }
              ],
              "one_liners": [
                {
                  "id": "ol_wf_1",
                  "date": "2026-12-16",
                  "category": "Economy",
                  "fact_en": "India forex reserves crossed USD 650 billion.",
                  "fact_hi": "भारत का विदेशी मुद्रा भंडार 650 अरब डॉलर के पार पहुंचा।"
                }
              ]
            }
        """.trimIndent()

        val payload = remote.parseRawJson(workflowJson).getOrThrow()
        assertEquals("2026-12-16T09:30:00+05:30", payload.resolvedUpdatedAt)

        val art = payload.allArticles().first().toEntity(ContentStatus.PUBLISHED)
        assertEquals(NewsCategory.STATE_GK.name, art.category)
        assertEquals("Bihar News", art.sourceName)
        assertEquals(listOf("UPSC", "BPSC", "SSC"), art.examTagList())
        assertEquals(listOf("Point 1", "Point 2", "Point 3"), art.bulletsEn())
        assertEquals("Capital: Patna", art.staticGkEn)
        assertEquals(ContentStatus.PUBLISHED, art.status)

        val mcq = payload.mcqs.first().toEntity(ContentStatus.PUBLISHED)!!
        assertEquals(NewsCategory.SCIENCE_TECH.name, mcq.category)
        assertEquals("MEDIUM", mcq.difficulty)
        assertEquals(ContentStatus.PUBLISHED, mcq.status)

        val ol = payload.oneLiners.first().toEntity(ContentStatus.PUBLISHED)!!
        assertEquals(NewsCategory.ECONOMY.name, ol.category)
        assertEquals("India forex reserves crossed USD 650 billion.", ol.textEn)
        assertEquals(ContentStatus.PUBLISHED, ol.status)
    }
}
