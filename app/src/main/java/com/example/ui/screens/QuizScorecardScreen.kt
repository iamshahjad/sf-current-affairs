package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.McqEntity
import com.example.data.model.LanguageMode
import com.example.ui.ScorecardCalculator
import com.example.ui.ScorecardSession
import com.example.ui.theme.HindFamily
import com.example.ui.theme.SfAmber
import com.example.ui.theme.SfAmberContainer
import com.example.ui.theme.SfDeepPurple
import com.example.ui.theme.SfErrorContainer
import com.example.ui.theme.SfErrorRed
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import com.example.ui.theme.SfSuccessContainer
import com.example.ui.theme.SfSuccessGreen
import com.example.ui.theme.SfVioletAccent
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun QuizScorecardScreen(
    scorecard: ScorecardSession,
    studentName: String,
    languageMode: LanguageMode,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showSolutions by remember(scorecard) { mutableStateOf(true) }
    val result = scorecard.result

    fun shareScorecard() {
        val nameLine = if (studentName.isNotBlank()) "Student: $studentName\n" else ""
        val shareBody = buildString {
            append("SF Current Affairs • Performance Scorecard\n")
            append(nameLine)
            append("${result.testTitle}\n")
            append("${scorecard.rankBadgeText}\n")
            append("Score: ${String.format(Locale.US, "%.2f", result.scoreObtained)} / ${result.maxScore.toInt()} ")
            append("(+${scorecard.positiveMarksPerQuestion}/-${scorecard.negativeMarksPerQuestion})\n")
            append("Accuracy: ${result.accuracyPercent}% | Time: ${ScorecardCalculator.formatDuration(result.timeTakenSeconds)}\n")
            append("Correct: ${result.correctCount} • Incorrect: ${result.incorrectCount} • Unattempted: ${result.unattemptedCount}\n")
            if (result.topicSummary.isNotBlank()) {
                append("Topics: ${result.topicSummary}\n")
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "SF Current Affairs Scorecard - ${result.testTitle}")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        context.startActivity(Intent.createChooser(intent, "Share Scorecard"))
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("quiz_scorecard_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onClose, modifier = Modifier.testTag("scorecard_close_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Tests")
                        }
                        Text(
                            text = "Result & Ranking",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = ::shareScorecard, modifier = Modifier.testTag("scorecard_top_share_button")) {
                        Icon(Icons.Filled.Share, contentDescription = "Share Scorecard", tint = SfRoyalPurple)
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = ::shareScorecard,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("scorecard_share_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Scorecard")
                    }
                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("scorecard_done_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                    ) {
                        Text("Back to Tests")
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Rank & Percentile Card
                item(key = "rank_hero") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(SfRoyalPurple, SfVioletAccent)))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SfAmberContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = Color(0xFF92400E),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = scorecard.sourceLabel.uppercase(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF92400E)
                                        )
                                    }
                                }
                                if (studentName.isNotBlank()) {
                                    Text(
                                        text = studentName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = SfLavenderStart
                                    )
                                }
                            }

                            Text(
                                text = result.testTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier.testTag("scorecard_rank_badge")
                            ) {
                                Text(
                                    text = scorecard.rankBadgeText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Core Metrics Grid
                item(key = "score_metrics") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ScorecardStatTile(
                                    label = "Total Score",
                                    value = "${String.format(Locale.US, "%.2f", result.scoreObtained)} / ${result.maxScore.toInt()}",
                                    sub = "+${scorecard.positiveMarksPerQuestion} / -${scorecard.negativeMarksPerQuestion}",
                                    accent = SfRoyalPurple,
                                    modifier = Modifier.weight(1f)
                                )
                                ScorecardStatTile(
                                    label = "Accuracy",
                                    value = "${result.accuracyPercent}%",
                                    sub = "Attempted ${result.correctCount + result.incorrectCount}/${result.totalQuestions}",
                                    accent = SfSuccessGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                ScorecardStatTile(
                                    label = "Time Taken",
                                    value = ScorecardCalculator.formatDuration(result.timeTakenSeconds),
                                    sub = "Total Time",
                                    accent = SfDeepPurple,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CountPill(
                                    label = "Correct",
                                    count = result.correctCount,
                                    bgColor = SfSuccessContainer,
                                    fgColor = SfSuccessGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                CountPill(
                                    label = "Incorrect",
                                    count = result.incorrectCount,
                                    bgColor = SfErrorContainer,
                                    fgColor = SfErrorRed,
                                    modifier = Modifier.weight(1f)
                                )
                                CountPill(
                                    label = "Unattempted",
                                    count = result.unattemptedCount,
                                    bgColor = SfAmberContainer,
                                    fgColor = Color(0xFF92400E),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Topic-Wise Accuracy Progress Bars
                if (scorecard.topicBreakdown.isNotEmpty()) {
                    item(key = "topic_breakdown") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Topic-Wise Accuracy",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                scorecard.topicBreakdown.forEach { item ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.topic,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${item.correct}/${item.total} (${item.percent}%)",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (item.percent >= 60) SfSuccessGreen else SfRoyalPurple
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { item.fraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = if (item.percent >= 60) SfSuccessGreen else SfRoyalPurple,
                                            trackColor = SfLavenderStart
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Review Solutions Header CTA
                item(key = "review_solutions_cta") {
                    Button(
                        onClick = {
                            if (!showSolutions) {
                                showSolutions = true
                            }
                            scope.launch {
                                listState.animateScrollToItem(4)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("scorecard_review_solutions_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                    ) {
                        Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Review Solutions (${scorecard.questions.size} Questions)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                if (showSolutions) {
                    itemsIndexed(scorecard.questions, key = { idx, q -> "sol_${q.id}_$idx" }) { index, mcq ->
                        SolutionReviewCard(
                            index = index + 1,
                            mcq = mcq,
                            chosenIndex = scorecard.userAnswers[mcq.id],
                            languageMode = languageMode
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorecardStatTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SfLavenderStart.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun CountPill(
    label: String,
    count: Int,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = fgColor)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fgColor)
        }
    }
}

@Composable
private fun SolutionReviewCard(
    index: Int,
    mcq: McqEntity,
    chosenIndex: Int?,
    languageMode: LanguageMode
) {
    val letters = listOf("A", "B", "C", "D")
    val optionsEn = listOf(mcq.optionAEn, mcq.optionBEn, mcq.optionCEn, mcq.optionDEn)
    val optionsHi = listOf(mcq.optionAHi, mcq.optionBHi, mcq.optionCHi, mcq.optionDHi)

    val isCorrect = chosenIndex != null && chosenIndex == mcq.correctIndex
    val isSkipped = chosenIndex == null

    val statusLabel = when {
        isSkipped -> "Unattempted"
        isCorrect -> "Correct"
        else -> "Incorrect"
    }
    val statusBg = when {
        isSkipped -> SfAmberContainer
        isCorrect -> SfSuccessContainer
        else -> SfErrorContainer
    }
    val statusFg = when {
        isSkipped -> Color(0xFF92400E)
        isCorrect -> SfSuccessGreen
        else -> SfErrorRed
    }

    fun formatOption(idx: Int): String {
        val en = optionsEn.getOrElse(idx) { "" }
        val hi = optionsHi.getOrElse(idx) { "" }
        return when (languageMode) {
            LanguageMode.HINDI -> "${letters[idx]}. ${hi.ifBlank { en }}"
            LanguageMode.ENGLISH -> "${letters[idx]}. $en"
            LanguageMode.BOTH -> if (hi.isNotBlank() && hi != en) "${letters[idx]}. $en / $hi" else "${letters[idx]}. $en"
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question $index • ${mcq.topic.ifBlank { mcq.category }}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SfRoyalPurple
                )
                Surface(shape = RoundedCornerShape(8.dp), color = statusBg) {
                    Text(
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusFg
                    )
                }
            }

            if (languageMode != LanguageMode.HINDI) {
                Text(mcq.questionEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
            if (languageMode != LanguageMode.ENGLISH && mcq.questionHi.isNotBlank()) {
                Text(
                    text = mcq.questionHi,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Your Answer: ${chosenIndex?.let { formatOption(it) } ?: "Not Attempted"}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = statusFg
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SfSuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Correct Answer: ${formatOption(mcq.correctIndex)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = SfSuccessGreen
                        )
                    }
                }
            }

            if (languageMode != LanguageMode.HINDI && mcq.explanationEn.isNotBlank()) {
                Text(
                    text = mcq.explanationEn,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (languageMode != LanguageMode.ENGLISH && mcq.explanationHi.isNotBlank()) {
                Text(
                    text = mcq.explanationHi,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (mcq.whyOthersIncorrectEn.isNotBlank()) {
                Text(
                    text = "Why other options are incorrect: ${mcq.whyOthersIncorrectEn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SfDeepPurple
                )
            }
        }
    }
}
