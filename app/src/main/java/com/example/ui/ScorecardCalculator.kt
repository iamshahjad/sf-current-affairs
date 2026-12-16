package com.example.ui

import com.example.data.local.McqEntity
import com.example.data.local.MockTestResultEntity
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

data class TopicAccuracy(
    val topic: String,
    val correct: Int,
    val total: Int
) {
    val fraction: Float get() = if (total > 0) (correct.toFloat() / total).coerceIn(0f, 1f) else 0f
    val percent: Int get() = if (total > 0) (correct * 100) / total else 0
}

data class ScorecardSession(
    val result: MockTestResultEntity,
    val questions: List<McqEntity>,
    val userAnswers: Map<String, Int>,
    val topicBreakdown: List<TopicAccuracy>,
    val estimatedRank: Int,
    val totalCandidates: Int = 15000,
    val percentile: Float,
    val positiveMarksPerQuestion: Float = 2.0f,
    val negativeMarksPerQuestion: Float = 0.66f,
    val sourceLabel: String = "Mock Test"
) {
    val rankBadgeText: String
        get() {
            val fmt = NumberFormat.getIntegerInstance(Locale.US)
            return "All-India Rank #${fmt.format(estimatedRank)} / ${fmt.format(totalCandidates)} • ${String.format(Locale.US, "%.1f", percentile)}%ile"
        }
}

object ScorecardCalculator {

    fun calculateRankAndPercentile(
        scoreObtained: Float,
        maxScore: Float,
        accuracyPercent: Int,
        attemptedCount: Int,
        totalQuestions: Int,
        timeTakenSeconds: Int,
        totalCandidates: Int = 15000
    ): Pair<Int, Float> {
        if (totalQuestions <= 0 || attemptedCount <= 0) {
            val basePercentile = 5.0f
            val baseRank = ((100f - basePercentile) / 100f * totalCandidates).roundToInt().coerceIn(1, totalCandidates)
            return baseRank to basePercentile
        }

        val scoreRatio = if (maxScore > 0f) (scoreObtained / maxScore).coerceIn(0f, 1f) else 0f
        val accuracyRatio = (accuracyPercent / 100f).coerceIn(0f, 1f)
        val expectedSeconds = (totalQuestions * 45).coerceAtLeast(30)
        val speedFactor = if (accuracyRatio >= 0.4f) {
            ((expectedSeconds - timeTakenSeconds).toFloat() / expectedSeconds.toFloat()).coerceIn(0f, 1f) * 0.08f
        } else {
            0f
        }

        val composite = (scoreRatio * 0.66f + accuracyRatio * 0.26f + speedFactor).coerceIn(0.02f, 0.996f)
        val rawPercentile = (composite * 99.6f).coerceIn(1.0f, 99.8f)
        val roundedPercentile = (rawPercentile * 10f).roundToInt() / 10f
        val rank = (((100f - roundedPercentile) / 100f) * totalCandidates)
            .roundToInt()
            .coerceIn(1, totalCandidates)
        return rank to roundedPercentile
    }

    fun buildScorecardSession(
        testId: String,
        testTitle: String,
        questions: List<McqEntity>,
        userAnswers: Map<String, Int>,
        timeTakenSeconds: Int,
        positiveMarks: Float = 2.0f,
        negativeMarks: Float = 0.66f,
        sourceLabel: String = "Mock Test"
    ): ScorecardSession {
        var correct = 0
        var incorrect = 0
        var unattempted = 0
        val topicStats = linkedMapOf<String, Pair<Int, Int>>()

        questions.forEach { q ->
            val topicName = q.topic.ifBlank { q.category }
            val prev = topicStats[topicName] ?: (0 to 0)
            val chosen = userAnswers[q.id]
            when {
                chosen == null -> {
                    unattempted++
                    topicStats[topicName] = prev.first to (prev.second + 1)
                }
                chosen == q.correctIndex -> {
                    correct++
                    topicStats[topicName] = (prev.first + 1) to (prev.second + 1)
                }
                else -> {
                    incorrect++
                    topicStats[topicName] = prev.first to (prev.second + 1)
                }
            }
        }

        val score = (correct * positiveMarks) - (incorrect * negativeMarks)
        val maxScore = questions.size * positiveMarks
        val attempted = correct + incorrect
        val accuracy = if (attempted > 0) (correct * 100) / attempted else 0
        val breakdown = topicStats.entries.map { (topic, pair) ->
            TopicAccuracy(topic = topic, correct = pair.first, total = pair.second)
        }
        val topicSummary = breakdown.joinToString(" • ") { "${it.topic}: ${it.correct}/${it.total}" }

        val (rank, percentile) = calculateRankAndPercentile(
            scoreObtained = score,
            maxScore = maxScore,
            accuracyPercent = accuracy,
            attemptedCount = attempted,
            totalQuestions = questions.size,
            timeTakenSeconds = timeTakenSeconds
        )

        val result = MockTestResultEntity(
            testId = testId,
            testTitle = testTitle,
            totalQuestions = questions.size,
            correctCount = correct,
            incorrectCount = incorrect,
            unattemptedCount = unattempted,
            scoreObtained = score,
            maxScore = maxScore,
            accuracyPercent = accuracy,
            timeTakenSeconds = timeTakenSeconds,
            topicSummary = topicSummary
        )

        return ScorecardSession(
            result = result,
            questions = questions,
            userAnswers = userAnswers,
            topicBreakdown = breakdown,
            estimatedRank = rank,
            percentile = percentile,
            positiveMarksPerQuestion = positiveMarks,
            negativeMarksPerQuestion = negativeMarks,
            sourceLabel = sourceLabel
        )
    }

    fun formatDuration(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
    }
}
