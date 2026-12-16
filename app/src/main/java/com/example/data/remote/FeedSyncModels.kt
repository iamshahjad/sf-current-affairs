package com.example.data.remote

import com.example.data.local.ArticleEntity
import com.example.data.local.McqEntity
import com.example.data.local.OneLinerEntity
import com.example.data.model.ContentStatus
import com.example.data.model.NewsCategory
import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.ToJson

data class FlexibleTags(val values: List<String> = emptyList())

class FlexibleTagsAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): FlexibleTags {
        return when (reader.peek()) {
            JsonReader.Token.BEGIN_ARRAY -> {
                val out = mutableListOf<String>()
                reader.beginArray()
                while (reader.hasNext()) {
                    if (reader.peek() == JsonReader.Token.STRING) {
                        val value = reader.nextString().trim()
                        if (value.isNotEmpty()) out.add(value)
                    } else {
                        reader.skipValue()
                    }
                }
                reader.endArray()
                FlexibleTags(out)
            }
            JsonReader.Token.STRING -> {
                val list = reader.nextString()
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                FlexibleTags(list)
            }
            else -> {
                reader.skipValue()
                FlexibleTags(emptyList())
            }
        }
    }

    @ToJson
    fun toJson(value: FlexibleTags): List<String> = value.values
}

@JsonClass(generateAdapter = true)
data class FeedPayloadDto(
    @Json(name = "updated_at") val updatedAt: String? = null,
    @Json(name = "generated_at") val generatedAt: String? = null,
    @Json(name = "news") val news: List<ArticleDto> = emptyList(),
    @Json(name = "articles") val articles: List<ArticleDto> = emptyList(),
    @Json(name = "mcqs") val mcqs: List<McqDto> = emptyList(),
    @Json(name = "one_liners") val oneLiners: List<OneLinerDto> = emptyList()
) {
    fun allArticles(): List<ArticleDto> = (news + articles).distinctBy { it.id.trim() }
    val resolvedUpdatedAt: String? get() = updatedAt?.takeIf { it.isNotBlank() } ?: generatedAt
}

@JsonClass(generateAdapter = true)
data class ArticleDto(
    @Json(name = "id") val id: String,
    @Json(name = "date") val date: String = "",
    @Json(name = "published_date") val publishedDate: String = "",
    @Json(name = "category") val category: String = "NATIONAL",
    @Json(name = "title_en") val titleEn: String,
    @Json(name = "title_hi") val titleHi: String = "",
    @Json(name = "bullets_en") val bulletsEn: List<String> = emptyList(),
    @Json(name = "bullets_hi") val bulletsHi: List<String> = emptyList(),
    @Json(name = "summary_points_en") val summaryPointsEn: List<String> = emptyList(),
    @Json(name = "summary_points_hi") val summaryPointsHi: List<String> = emptyList(),
    @Json(name = "summary_en") val summaryEn: String = "",
    @Json(name = "summary_hi") val summaryHi: String = "",
    @Json(name = "detailed_notes_en") val detailedNotesEn: String = "",
    @Json(name = "detailed_notes_hi") val detailedNotesHi: String = "",
    @Json(name = "static_gk_en") val staticGkEn: String = "",
    @Json(name = "static_gk_hi") val staticGkHi: String = "",
    @Json(name = "why_in_news_en") val whyInNewsEn: String = "",
    @Json(name = "why_in_news_hi") val whyInNewsHi: String = "",
    @Json(name = "exam_tags") val examTags: FlexibleTags = FlexibleTags(),
    @Json(name = "source_name") val sourceName: String = "",
    @Json(name = "source") val source: String = "",
    @Json(name = "source_url") val sourceUrl: String = "",
    @Json(name = "status") val status: String? = null
) {
    fun toEntity(defaultStatus: String = ContentStatus.PENDING_REVIEW): ArticleEntity {
        val resolvedStatus = when (status?.uppercase()) {
            ContentStatus.PUBLISHED -> ContentStatus.PUBLISHED
            ContentStatus.PENDING_REVIEW -> ContentStatus.PENDING_REVIEW
            else -> defaultStatus
        }
        val resolvedDate = date.trim().ifEmpty { publishedDate.trim() }
        val resolvedPointsEn = when {
            bulletsEn.isNotEmpty() -> bulletsEn.joinToString("\n")
            summaryPointsEn.isNotEmpty() -> summaryPointsEn.joinToString("\n")
            else -> summaryEn.trim()
        }
        val resolvedPointsHi = when {
            bulletsHi.isNotEmpty() -> bulletsHi.joinToString("\n")
            summaryPointsHi.isNotEmpty() -> summaryPointsHi.joinToString("\n")
            else -> summaryHi.trim()
        }
        val resolvedSource = sourceName.trim().ifEmpty { source.trim() }.ifEmpty { "Verified Source" }
        val resolvedTags = examTags.values.joinToString(",").ifBlank { "UPSC,BPSC,SSC,State PCS" }
        val resolvedCategory = NewsCategory.fromKey(category).name

        return ArticleEntity(
            id = id.trim(),
            date = resolvedDate,
            category = resolvedCategory,
            titleEn = titleEn.trim(),
            titleHi = titleHi.trim().ifEmpty { titleEn.trim() },
            summaryPointsEn = resolvedPointsEn,
            summaryPointsHi = resolvedPointsHi,
            detailedNotesEn = detailedNotesEn.trim(),
            detailedNotesHi = detailedNotesHi.trim(),
            staticGkEn = staticGkEn.trim(),
            staticGkHi = staticGkHi.trim(),
            whyInNewsEn = whyInNewsEn.trim(),
            whyInNewsHi = whyInNewsHi.trim(),
            examTags = resolvedTags,
            sourceName = resolvedSource,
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
    @Json(name = "date") val date: String = "",
    @Json(name = "category") val category: String = "NATIONAL",
    @Json(name = "difficulty") val difficulty: String = "MEDIUM",
    @Json(name = "exam_tags") val examTags: FlexibleTags = FlexibleTags(),
    @Json(name = "question_en") val questionEn: String,
    @Json(name = "question_hi") val questionHi: String = "",
    @Json(name = "options_en") val optionsEn: List<String>,
    @Json(name = "options_hi") val optionsHi: List<String> = emptyList(),
    @Json(name = "correct_index") val correctIndex: Int,
    @Json(name = "explanation_en") val explanationEn: String = "",
    @Json(name = "explanation_hi") val explanationHi: String = "",
    @Json(name = "source_reference") val sourceReference: String = "",
    @Json(name = "source") val source: String = "",
    @Json(name = "status") val status: String? = null
) {
    fun toEntity(defaultStatus: String = ContentStatus.PENDING_REVIEW): McqEntity? {
        if (optionsEn.size < 4) return null
        val resolvedStatus = when (status?.uppercase()) {
            ContentStatus.PUBLISHED -> ContentStatus.PUBLISHED
            ContentStatus.PENDING_REVIEW -> ContentStatus.PENDING_REVIEW
            else -> defaultStatus
        }
        val resolvedCategory = NewsCategory.fromKey(category).name
        val resolvedTags = examTags.values.joinToString(",").ifBlank { "UPSC,BPSC,SSC" }
        val resolvedSource = sourceReference.trim().ifEmpty { source.trim() }.ifEmpty { "Verified Source" }
        return McqEntity(
            id = id.trim(),
            articleId = articleId?.trim(),
            date = date.trim(),
            category = resolvedCategory,
            topic = category.trim().ifEmpty { "Current Affairs" },
            examTags = resolvedTags,
            difficulty = difficulty.trim().uppercase().ifEmpty { "MEDIUM" },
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
            sourceReference = resolvedSource,
            status = resolvedStatus
        )
    }
}

@JsonClass(generateAdapter = true)
data class OneLinerDto(
    @Json(name = "id") val id: String,
    @Json(name = "date") val date: String = "",
    @Json(name = "category") val category: String = "NATIONAL",
    @Json(name = "text_en") val textEn: String = "",
    @Json(name = "text_hi") val textHi: String = "",
    @Json(name = "fact_en") val factEn: String = "",
    @Json(name = "fact_hi") val factHi: String = "",
    @Json(name = "status") val status: String? = null
) {
    fun toEntity(defaultStatus: String = ContentStatus.PENDING_REVIEW): OneLinerEntity? {
        val resolvedEn = textEn.trim().ifEmpty { factEn.trim() }
        if (resolvedEn.isEmpty()) return null
        val resolvedHi = textHi.trim().ifEmpty { factHi.trim() }.ifEmpty { resolvedEn }
        val resolvedStatus = when (status?.uppercase()) {
            ContentStatus.PUBLISHED -> ContentStatus.PUBLISHED
            ContentStatus.PENDING_REVIEW -> ContentStatus.PENDING_REVIEW
            else -> defaultStatus
        }
        val resolvedCategory = NewsCategory.fromKey(category).name
        return OneLinerEntity(
            id = id.trim(),
            date = date.trim(),
            category = resolvedCategory,
            textEn = resolvedEn,
            textHi = resolvedHi,
            status = resolvedStatus
        )
    }
}
