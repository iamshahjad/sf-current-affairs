package com.example.data.ai

import android.util.Log
import com.example.data.local.ArticleEntity
import com.example.data.local.McqEntity
import com.example.data.local.OneLinerEntity
import com.example.data.model.ContentStatus
import com.example.data.model.NewsCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "GeminiExamRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class GeneratedDraftBundle(
    val article: ArticleEntity,
    val mcqs: List<McqEntity>,
    val oneLiner: OneLinerEntity,
    val verificationWarnings: String
)

class GeminiExamRepository {

    private val draftSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "category" to Schema.enumeration(NewsCategory.entries.map { it.name }),
                "title_en" to Schema.string("Concise exam-focused headline in English"),
                "title_hi" to Schema.string("Accurate Hindi translation of headline in Devanagari"),
                "summary_points_en" to Schema.array(Schema.string(), "3 crisp English bullet facts"),
                "summary_points_hi" to Schema.array(Schema.string(), "3 crisp Hindi bullet facts"),
                "why_in_news_en" to Schema.string("1-2 sentences explaining why in news"),
                "why_in_news_hi" to Schema.string("Hindi explanation of why in news"),
                "background_en" to Schema.string("Concise background context for UPSC/BPSC"),
                "background_hi" to Schema.string("Hindi background context"),
                "static_gk_en" to Schema.string("Related static GK facts"),
                "static_gk_hi" to Schema.string("Related static GK facts in Hindi"),
                "exam_tags" to Schema.string("Comma separated exam tags like UPSC,BPSC,SSC"),
                "one_liner_en" to Schema.string("Single crisp revision sentence in English"),
                "one_liner_hi" to Schema.string("Single crisp revision sentence in Hindi"),
                "verification_warnings" to Schema.string("Dates/figures/claims admin must verify against primary source"),
                "mcq_question_en" to Schema.string("Exam-grade MCQ question in English"),
                "mcq_question_hi" to Schema.string("Exam-grade MCQ question in Hindi"),
                "mcq_options_en" to Schema.array(Schema.string(), "Exactly 4 English options"),
                "mcq_options_hi" to Schema.array(Schema.string(), "Exactly 4 Hindi options"),
                "mcq_correct_index" to Schema.integer("0-based index of the single unambiguous correct option (0-3)"),
                "mcq_explanation_en" to Schema.string("Detailed explanation in English"),
                "mcq_explanation_hi" to Schema.string("Detailed explanation in Hindi")
            )
        )
    }

    private fun draftGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = draftSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryDraftModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = draftGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are an Indian Competitive Exam (UPSC, BPSC, BSSC, SSC, Banking) Content Specialist. " +
                        "Never copy copyrighted text verbatim; produce original bilingual (English & Hindi Devanagari) " +
                        "educational notes and unambiguous MCQs. Explicitly flag figures or dates that require primary source verification."
                )
            }
        )
    }

    private val fallbackDraftModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = draftGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are an Indian Competitive Exam (UPSC, BPSC, BSSC, SSC, Banking) Content Specialist. " +
                        "Produce original bilingual (English & Hindi Devanagari) educational notes and unambiguous MCQs."
                )
            }
        )
    }

    private val primaryTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content {
                text(
                    "You are a concise bilingual Indian competitive exam mentor (UPSC/BPSC/SSC). " +
                        "Explain concepts clearly with Prelims & Mains points and note when facts should be cross-checked with PIB/RBI/official releases."
                )
            }
        )
    }

    private val fallbackTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generatePendingDraft(
        topicOrNotes: String,
        sourceName: String,
        sourceUrl: String
    ): Result<GeneratedDraftBundle> {
        return try {
            val prompt = """
                Analyze this current affairs input and produce a complete bilingual (English + Hindi) competitive exam study pack.
                Source: $sourceName ($sourceUrl)
                Input:
                $topicOrNotes
            """.trimIndent()

            val jsonString = runWithFallback(primaryDraftModel, fallbackDraftModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty response."))
            }

            val obj = JSONObject(jsonString)
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val stamp = System.currentTimeMillis()
            val artId = "ai_art_$stamp"
            val category = NewsCategory.fromKey(obj.optString("category", "NATIONAL")).name

            val pointsEnArr = obj.optJSONArray("summary_points_en")
            val pointsEn = if (pointsEnArr != null) {
                (0 until pointsEnArr.length()).joinToString("\n") { pointsEnArr.getString(it) }
            } else ""

            val pointsHiArr = obj.optJSONArray("summary_points_hi")
            val pointsHi = if (pointsHiArr != null) {
                (0 until pointsHiArr.length()).joinToString("\n") { pointsHiArr.getString(it) }
            } else ""

            val warnings = obj.optString("verification_warnings", "Verify dates and figures before publishing.")

            val article = ArticleEntity(
                id = artId,
                date = today,
                category = category,
                titleEn = obj.optString("title_en"),
                titleHi = obj.optString("title_hi"),
                summaryPointsEn = pointsEn,
                summaryPointsHi = pointsHi,
                whyInNewsEn = obj.optString("why_in_news_en"),
                whyInNewsHi = obj.optString("why_in_news_hi"),
                backgroundEn = obj.optString("background_en"),
                backgroundHi = obj.optString("background_hi"),
                detailedNotesEn = "AI Quality Checklist: $warnings",
                detailedNotesHi = obj.optString("static_gk_hi"),
                staticGkEn = obj.optString("static_gk_en"),
                staticGkHi = obj.optString("static_gk_hi"),
                examTags = obj.optString("exam_tags", "UPSC,BPSC,SSC"),
                sourceName = sourceName.ifBlank { "AI Research Draft" },
                sourceUrl = sourceUrl.ifBlank { "https://pib.gov.in/" },
                isAiGenerated = true,
                verificationStatus = "AI_DRAFT_NEEDS_REVIEW",
                status = ContentStatus.PENDING_REVIEW
            )

            val optsEnArr = obj.optJSONArray("mcq_options_en")
            val optsHiArr = obj.optJSONArray("mcq_options_hi")
            val optsEn = (0 until 4).map { i -> optsEnArr?.optString(i).orEmpty().ifBlank { "Option ${i + 1}" } }
            val optsHi = (0 until 4).map { i -> optsHiArr?.optString(i).orEmpty().ifBlank { optsEn[i] } }

            val mcq = McqEntity(
                id = "ai_mcq_$stamp",
                articleId = artId,
                date = today,
                category = category,
                examTags = article.examTags,
                difficulty = "MEDIUM",
                questionEn = obj.optString("mcq_question_en"),
                questionHi = obj.optString("mcq_question_hi"),
                optionAEn = optsEn[0],
                optionAHi = optsHi[0],
                optionBEn = optsEn[1],
                optionBHi = optsHi[1],
                optionCEn = optsEn[2],
                optionCHi = optsHi[2],
                optionDEn = optsEn[3],
                optionDHi = optsHi[3],
                correctIndex = obj.optInt("mcq_correct_index", 0).coerceIn(0, 3),
                explanationEn = obj.optString("mcq_explanation_en"),
                explanationHi = obj.optString("mcq_explanation_hi"),
                sourceReference = article.sourceName,
                isAiGenerated = true,
                status = ContentStatus.PENDING_REVIEW
            )

            val oneLiner = OneLinerEntity(
                id = "ai_ol_$stamp",
                date = today,
                category = category,
                examTags = article.examTags,
                textEn = obj.optString("one_liner_en"),
                textHi = obj.optString("one_liner_hi"),
                status = ContentStatus.PENDING_REVIEW
            )

            Result.success(
                GeneratedDraftBundle(
                    article = article,
                    mcqs = listOf(mcq),
                    oneLiner = oneLiner,
                    verificationWarnings = warnings
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate AI draft", e)
            Result.failure(e)
        }
    }

    fun streamExamTutorReply(
        contextSummary: String,
        question: String,
        preferHindi: Boolean
    ): Flow<String> = flow {
        val langNote = if (preferHindi) "Respond primarily in clear Hindi (Devanagari) with key English exam terms." else "Respond clearly in English (and add Hindi key terms if helpful)."
        val prompt = """
            $langNote
            Article/Question Context:
            $contextSummary

            Student Doubt:
            $question
        """.trimIndent()

        val buffer = StringBuilder()
        runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
        }
        if (buffer.isEmpty()) {
            throw IllegalStateException("AI Tutor returned an empty response.")
        }
    }

    suspend fun runDraftQualityCheck(article: ArticleEntity): Result<String> {
        return try {
            val prompt = """
                Review this pending Current Affairs draft for competitive exam quality and factual safety:
                Title (EN): ${article.titleEn}
                Title (HI): ${article.titleHi}
                Summary (EN): ${article.summaryPointsEn}
                Source: ${article.sourceName} (${article.sourceUrl})

                Check for:
                1. Ambiguous numbers, dates, or unsupported claims.
                2. English-Hindi translation alignment.
                3. Source attribution completeness.
                Provide a crisp 4-bullet Quality Audit for the human editor.
            """.trimIndent()

            val report = runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (report.isBlank()) {
                Result.failure(IllegalStateException("Quality audit returned empty text."))
            } else {
                Result.success(report)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Quality check failed", e)
            Result.failure(e)
        }
    }
}
