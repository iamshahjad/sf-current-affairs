package com.example.data.remote

import com.example.data.local.ArticleEntity
import com.example.data.local.McqEntity
import com.example.data.local.OneLinerEntity
import com.example.data.model.ContentStatus
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FeedPayloadDto(
    @Json(name = "generated_at") val generatedAt: String? = null,
    @Json(name = "articles") val articles: List<ArticleDto> = emptyList(),
    @Json(name = "mcqs") val mcqs: List<McqDto> = emptyList(),
    @Json(name = "one_liners") val oneLiners: List<OneLinerDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ArticleDto(
    @Json(name = "id") val id: String,
    @Json(name = "date") val date: String,
    @Json(name = "category") val category: String = "NATIONAL",
    @Json(name = "title_en") val titleEn: String,
    @Json(name = "title_hi") val titleHi: String = "",
    @Json(name = "summary_points_en") val summaryPointsEn: List<String> = emptyList(),
    @Json(name = "summary_points_hi") val summaryPointsHi: List<String> = emptyList(),
    @Json(name = "detailed_notes_en") val detailedNotesEn: String = "",
    @Json(name = "detailed_notes_hi") val detailedNotesHi: String = "",
    @Json(name = "source_name") val sourceName: String = "Verified Source",
    @Json(name = "source_url") val sourceUrl: String = "",
    @Json(name = "status") val status: String? = null
) {
    fun toEntity(defaultStatus: String = ContentStatus.PENDING_REVIEW): ArticleEntity {
        val resolvedStatus = when (status?.uppercase()) {
            ContentStatus.PUBLISHED -> ContentStatus.PUBLISHED
            ContentStatus.PENDING_REVIEW -> ContentStatus.PENDING_REVIEW
            else -> defaultStatus
        }
        return ArticleEntity(
            id = id.trim(),
            date = date.trim(),
            category = category.trim().uppercase(),
            titleEn = titleEn.trim(),
            titleHi = titleHi.trim().ifEmpty { titleEn.trim() },
            summaryPointsEn = summaryPointsEn.joinToString("\n"),
            summaryPointsHi = summaryPointsHi.joinToString("\n"),
            detailedNotesEn = detailedNotesEn.trim(),
            detailedNotesHi = detailedNotesHi.trim(),
            sourceName = sourceName.trim(),
            sourceUrl = sourceUrl.trim(),
            isBookmarked = false,
            status = resolvedStatus
        )
    }
}

@JsonClass(generateAdapter = true)
data class McqDto(
    @Json(name = "id") val id: String,
    @Json(name = "article_id") val articleId: String? = null,
    @Json(name = "date") val date: String,
    @Json(name = "category") val category: String = "NATIONAL",
    @Json(name = "question_en") val questionEn: String,
    @Json(name = "question_hi") val questionHi: String = "",
    @Json(name = "options_en") val optionsEn: List<String>,
    @Json(name = "options_hi") val optionsHi: List<String> = emptyList(),
    @Json(name = "correct_index") val correctIndex: Int,
    @Json(name = "explanation_en") val explanationEn: String = "",
    @Json(name = "explanation_hi") val explanationHi: String = "",
    @Json(name = "status") val status: String? = null
) {
    fun toEntity(defaultStatus: String = ContentStatus.PENDING_REVIEW): McqEntity? {
        if (optionsEn.size < 4) return null
        val resolvedStatus = when (status?.uppercase()) {
            ContentStatus.PUBLISHED -> ContentStatus.PUBLISHED
            ContentStatus.PENDING_REVIEW -> ContentStatus.PENDING_REVIEW
            else -> defaultStatus
        }
        return McqEntity(
            id = id.trim(),
            articleId = articleId?.trim(),
            date = date.trim(),
            category = category.trim().uppercase(),
            questionEn = questionEn.trim(),
            questionHi = questionHi.trim().ifEmpty { questionEn.trim() },
            optionAEn = optionsEn[0].trim(),
            optionAHi = optionsHi.getOrNull(0)?.trim().orEmpty().ifEmpty { optionsEn[0].trim() },
            optionBEn = optionsEn[1].trim(),
            optionBHi = optionsHi.getOrNull(1)?.trim().orEmpty().ifEmpty { optionsEn[1].trim() },
            optionCEn = optionsEn[2].trim(),
            optionCHi = optionsHi.getOrNull(2)?.trim().orEmpty().ifEmpty { optionsEn[2].trim() },
            optionDEn = optionsEn[3].trim(),
            optionDHi = optionsHi.getOrNull(3)?.trim().orEmpty().ifEmpty { optionsEn[3].trim() },
            correctIndex = correctIndex.coerceIn(0, 3),
            explanationEn = explanationEn.trim(),
            explanationHi = explanationHi.trim(),
            status = resolvedStatus
        )
    }
}

@JsonClass(generateAdapter = true)
data class OneLinerDto(
    @Json(name = "id") val id: String,
    @Json(name = "date") val date: String,
    @Json(name = "category") val category: String = "NATIONAL",
    @Json(name = "text_en") val textEn: String,
    @Json(name = "text_hi") val textHi: String = "",
    @Json(name = "status") val status: String? = null
) {
    fun toEntity(defaultStatus: String = ContentStatus.PENDING_REVIEW): OneLinerEntity {
        val resolvedStatus = when (status?.uppercase()) {
            ContentStatus.PUBLISHED -> ContentStatus.PUBLISHED
            ContentStatus.PENDING_REVIEW -> ContentStatus.PENDING_REVIEW
            else -> defaultStatus
        }
        return OneLinerEntity(
            id = id.trim(),
            date = date.trim(),
            category = category.trim().uppercase(),
            textEn = textEn.trim(),
            textHi = textHi.trim().ifEmpty { textEn.trim() },
            status = resolvedStatus
        )
    }
}
