package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.McqEntity
import com.example.data.local.MockTestEntity
import com.example.data.local.MockTestResultEntity
import com.example.data.model.LanguageMode
import com.example.data.model.NewsCategory
import com.example.ui.ActiveMockSession
import com.example.ui.MainUiState
import com.example.ui.PracticeFilterMode
import com.example.ui.PracticeSubTab
import com.example.ui.components.formatFriendlyDate
import com.example.ui.theme.HindFamily
import com.example.ui.theme.SfAmber
import com.example.ui.theme.SfAmberContainer
import com.example.ui.theme.SfDeepPurple
import com.example.ui.theme.SfErrorBorder
import com.example.ui.theme.SfErrorContainer
import com.example.ui.theme.SfErrorRed
import com.example.ui.theme.SfLavenderBorder
import com.example.ui.theme.SfLavenderEnd
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import com.example.ui.theme.SfSuccessBorder
import com.example.ui.theme.SfSuccessContainer
import com.example.ui.theme.SfSuccessGreen
import kotlinx.coroutines.delay

@Composable
fun PracticeHubScreen(
    uiState: MainUiState,
    onSelectSubTab: (PracticeSubTab) -> Unit,
    onSelectFilterMode: (PracticeFilterMode) -> Unit,
    onSelectMcqAnswer: (McqEntity, Int) -> Unit,
    onResetMcqProgress: () -> Unit,
    onSubmitDailyQuiz: () -> Unit,
    onToggleMcqBookmark: (McqEntity) -> Unit,
    onStartMockTest: (MockTestEntity) -> Unit,
    onSelectMockOption: (String, Int) -> Unit,
    onClearMockOption: (String) -> Unit,
    onToggleMarkForReview: (String) -> Unit,
    onJumpMockQuestion: (Int) -> Unit,
    onTickMockTimer: () -> Unit,
    onSubmitMockTest: () -> Unit,
    onDismissMockResult: () -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMock = uiState.activeMockSession
    if (activeMock != null) {
        BackHandler { onSubmitMockTest() }
        LaunchedEffect(activeMock.test.id) {
            while (true) {
                delay(1000L)
                onTickMockTimer()
            }
        }
        MockTestSimulatorView(
            session = activeMock,
            languageMode = uiState.languageMode,
            onSelectOption = onSelectMockOption,
            onClearOption = onClearMockOption,
            onToggleMark = onToggleMarkForReview,
            onJumpQuestion = onJumpMockQuestion,
            onSubmit = onSubmitMockTest,
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = uiState.practiceSubTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SfRoyalPurple
        ) {
            PracticeSubTab.entries.forEach { tab ->
                Tab(
                    selected = uiState.practiceSubTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    text = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }

        when (uiState.practiceSubTab) {
            PracticeSubTab.DAILY_MCQ -> {
                DailyMcqContent(
                    uiState = uiState,
                    onSelectFilter = onSelectFilterMode,
                    onSelectAnswer = onSelectMcqAnswer,
                    onResetProgress = onResetMcqProgress,
                    onSubmitDailyQuiz = onSubmitDailyQuiz,
                    onToggleBookmark = onToggleMcqBookmark
                )
            }

            PracticeSubTab.MOCK_TEST -> {
                MockTestDirectoryView(
                    uiState = uiState,
                    onStartTest = onStartMockTest,
                    onDismissResult = onDismissMockResult
                )
            }

            PracticeSubTab.SMART_REVISION -> {
                SmartRevisionView(
                    uiState = uiState,
                    onSelectMcqAnswer = onSelectMcqAnswer,
                    onToggleMcqBookmark = onToggleMcqBookmark,
                    onDeleteNote = onDeleteNote
                )
            }
        }
    }
}

@Composable
private fun DailyMcqContent(
    uiState: MainUiState,
    onSelectFilter: (PracticeFilterMode) -> Unit,
    onSelectAnswer: (McqEntity, Int) -> Unit,
    onResetProgress: () -> Unit,
    onSubmitDailyQuiz: () -> Unit,
    onToggleBookmark: (McqEntity) -> Unit
) {
    val mcqs = uiState.filteredMcqs
    val answered = uiState.mcqAnsweredCount
    val correct = uiState.mcqCorrectCount
    val accuracy = if (answered > 0) (correct * 100) / answered else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "mcq_score_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(SfLavenderStart, SfLavenderEnd)))
                    .border(1.dp, SfLavenderBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Exam Practice",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Score: $correct/${mcqs.size} • Attempted: $answered • Accuracy: $accuracy%",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SfDeepPurple,
                                modifier = Modifier.testTag("mcq_live_score")
                            )
                        }
                        OutlinedButton(
                            onClick = onResetProgress,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("mcq_reset_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                    if (mcqs.isNotEmpty()) {
                        Button(
                            onClick = onSubmitDailyQuiz,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_daily_quiz_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Submit Quiz & View Scorecard")
                        }
                    }
                }
            }
        }

        item(key = "mcq_filter_modes") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PracticeFilterMode.entries, key = { it.name }) { mode ->
                    val selected = uiState.practiceFilter == mode
                    Surface(
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        onClick = { onSelectFilter(mode) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) SfRoyalPurple else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) SfRoyalPurple else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = mode.label,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        itemsIndexed(mcqs, key = { _, item -> item.id }) { index, mcq ->
            McqCard(
                index = index + 1,
                mcq = mcq,
                languageMode = uiState.languageMode,
                onSelectOption = { opt -> onSelectAnswer(mcq, opt) },
                onToggleBookmark = { onToggleBookmark(mcq) }
            )
        }

        if (mcqs.isNotEmpty()) {
            item(key = "daily_quiz_bottom_submit") {
                Button(
                    onClick = onSubmitDailyQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_daily_quiz_bottom_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                ) {
                    Text(
                        text = "Submit Daily Quiz & View Rank Scorecard",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun McqCard(
    index: Int,
    mcq: McqEntity,
    languageMode: LanguageMode,
    onSelectOption: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    var explanationExpanded by remember(mcq.id) { mutableStateOf(false) }
    val category = NewsCategory.fromKey(mcq.category)
    val isAnswered = mcq.selectedIndex != null

    val optionsEn = listOf(mcq.optionAEn, mcq.optionBEn, mcq.optionCEn, mcq.optionDEn)
    val optionsHi = listOf(mcq.optionAHi, mcq.optionBHi, mcq.optionCHi, mcq.optionDHi)
    val letters = listOf("A", "B", "C", "D")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mcq_card_${mcq.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SfRoyalPurple) {
                        Text(
                            text = "Q$index",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = SfLavenderStart) {
                        Text(
                            text = category.shortLabel,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SfRoyalPurple
                        )
                    }
                    if (mcq.isPyq) {
                        Surface(shape = RoundedCornerShape(6.dp), color = SfAmberContainer) {
                            Text(
                                text = mcq.pyqYear.ifBlank { "PYQ" },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                    Text(
                        text = mcq.difficulty,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_mcq_${mcq.id}")
                ) {
                    Icon(
                        imageVector = if (mcq.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark MCQ",
                        tint = if (mcq.isBookmarked) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (languageMode == LanguageMode.ENGLISH || languageMode == LanguageMode.BOTH) {
                Text(
                    text = mcq.questionEn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            if (languageMode == LanguageMode.HINDI || languageMode == LanguageMode.BOTH) {
                if (languageMode == LanguageMode.BOTH) Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mcq.questionHi,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = HindFamily,
                        fontWeight = if (languageMode == LanguageMode.HINDI) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (languageMode == LanguageMode.HINDI) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                optionsEn.indices.forEach { optIndex ->
                    val isSelected = mcq.selectedIndex == optIndex
                    val isCorrectOption = mcq.correctIndex == optIndex

                    val bgColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface
                        isCorrectOption -> SfSuccessContainer
                        isSelected && !isCorrectOption -> SfErrorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.outline
                        isCorrectOption -> SfSuccessBorder
                        isSelected && !isCorrectOption -> SfErrorBorder
                        else -> MaterialTheme.colorScheme.outline
                    }
                    val badgeBg = when {
                        !isAnswered -> MaterialTheme.colorScheme.surfaceVariant
                        isCorrectOption -> SfSuccessGreen
                        isSelected && !isCorrectOption -> SfErrorRed
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeText = if (isAnswered && (isCorrectOption || isSelected)) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("mcq_option_${mcq.id}_$optIndex"),
                        onClick = { onSelectOption(optIndex) },
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(if (isAnswered && (isCorrectOption || isSelected)) 1.5.dp else 1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(letters[optIndex], style = MaterialTheme.typography.labelLarge, color = badgeText)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    if (languageMode == LanguageMode.ENGLISH || languageMode == LanguageMode.BOTH) {
                                        Text(optionsEn[optIndex], style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (languageMode == LanguageMode.HINDI || languageMode == LanguageMode.BOTH) {
                                        Text(
                                            optionsHi[optIndex],
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindFamily),
                                            color = if (languageMode == LanguageMode.HINDI) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (isAnswered) {
                                if (isCorrectOption) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = SfSuccessGreen, modifier = Modifier.size(20.dp))
                                } else if (isSelected) {
                                    Icon(Icons.Filled.Cancel, contentDescription = "Incorrect", tint = SfErrorRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { explanationExpanded = !explanationExpanded }
                    .testTag("mcq_explanation_toggle_${mcq.id}")
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("View Explanation (EN / हिंदी)", style = MaterialTheme.typography.labelLarge, color = SfRoyalPurple)
                        Icon(
                            imageVector = if (explanationExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle explanation",
                            tint = SfRoyalPurple
                        )
                    }
                    AnimatedVisibility(visible = explanationExpanded) {
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(mcq.explanationEn, style = MaterialTheme.typography.bodyMedium)
                            if (mcq.explanationHi.isNotBlank()) {
                                Text(
                                    mcq.explanationHi,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (mcq.whyOthersIncorrectEn.isNotBlank()) {
                                Text(
                                    "Why other options are incorrect: ${mcq.whyOthersIncorrectEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SfDeepPurple
                                )
                            }
                            Text(
                                "Source: ${mcq.sourceReference} • Tags: ${mcq.examTags}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MockTestDirectoryView(
    uiState: MainUiState,
    onStartTest: (MockTestEntity) -> Unit,
    onDismissResult: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        uiState.latestMockResult?.let { result ->
            item(key = "latest_mock_result") {
                MockResultCard(result = result, onDismiss = onDismissResult)
            }
        }

        item(key = "mock_tests_header") {
            Text(
                text = "Exam Simulator & Mock Tests",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(uiState.mockTests, key = { it.id }) { test ->
            val qCount = test.questionIdsCsv.split(",").count { it.isNotBlank() }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = SfLavenderStart) {
                            Text(
                                text = "${test.testType} • ${test.examTag}",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SfRoyalPurple
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(test.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "$qCount Qs • ${test.durationMinutes} min • +${test.positiveMarks} / -${test.negativeMarks}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = { onStartTest(test) },
                        colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Start")
                    }
                }
            }
        }

        if (uiState.mockResults.isNotEmpty()) {
            item(key = "past_results_header") {
                Text(
                    text = "Recent Test History",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SfRoyalPurple
                )
            }
            items(uiState.mockResults.take(5), key = { "res_${it.id}" }) { res ->
                MockResultCard(result = res, onDismiss = null)
            }
        }
    }
}

@Composable
private fun MockResultCard(
    result: MockTestResultEntity,
    onDismiss: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SfLavenderStart.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, SfRoyalPurple.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Result: ${result.testTitle}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SfRoyalPurple,
                    modifier = Modifier.weight(1f)
                )
                if (onDismiss != null) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
            }
            Text(
                text = "Marks: ${String.format("%.2f", result.scoreObtained)} / ${result.maxScore.toInt()} • Accuracy: ${result.accuracyPercent}% • Time: ${result.timeTakenSeconds}s",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "Correct: ${result.correctCount} • Incorrect: ${result.incorrectCount} • Unattempted: ${result.unattemptedCount}",
                style = MaterialTheme.typography.bodySmall
            )
            if (result.topicSummary.isNotBlank()) {
                Text(
                    text = "Topic Analysis: ${result.topicSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MockTestSimulatorView(
    session: ActiveMockSession,
    languageMode: LanguageMode,
    onSelectOption: (String, Int) -> Unit,
    onClearOption: (String) -> Unit,
    onToggleMark: (String) -> Unit,
    onJumpQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = session.questions[session.currentIndex]
    val selected = session.answers[question.id]
    val isMarked = question.id in session.markedForReview
    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val optionsEn = listOf(question.optionAEn, question.optionBEn, question.optionCEn, question.optionDEn)
    val optionsHi = listOf(question.optionAHi, question.optionBHi, question.optionCHi, question.optionDHi)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SfLavenderStart,
                border = BorderStroke(1.dp, SfLavenderBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.test.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "Q ${session.currentIndex + 1} of ${session.questions.size} • +${session.test.positiveMarks}/-${session.test.negativeMarks}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = SfRoyalPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SfRoyalPurple
                        )
                    }
                }
            }
        }

        // Question Palette
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                session.questions.forEachIndexed { idx, q ->
                    val answered = session.answers.containsKey(q.id)
                    val marked = q.id in session.markedForReview
                    val current = idx == session.currentIndex
                    val bg = when {
                        current -> SfRoyalPurple
                        marked -> SfAmber
                        answered -> SfSuccessGreen
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val fg = if (current || marked || answered) Color.White else MaterialTheme.colorScheme.onSurface
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { onJumpQuestion(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, color = fg)
                    }
                }
            }
        }

        // Current Question & Options
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (languageMode != LanguageMode.HINDI) {
                        Text(question.questionEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    if (languageMode != LanguageMode.ENGLISH) {
                        Text(
                            question.questionHi,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    optionsEn.indices.forEach { idx ->
                        val isSelected = selected == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize(),
                            onClick = { onSelectOption(question.id, idx) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SfLavenderStart else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (languageMode != LanguageMode.HINDI) Text(optionsEn[idx], style = MaterialTheme.typography.bodyMedium)
                                if (languageMode != LanguageMode.ENGLISH) Text(optionsHi[idx], style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindFamily))
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onToggleMark(question.id) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isMarked) "Marked" else "Review")
                }
                OutlinedButton(
                    onClick = { onClearOption(question.id) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Clear")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onJumpQuestion(session.currentIndex - 1) },
                    enabled = session.currentIndex > 0,
                    modifier = Modifier.weight(1f)
                ) { Text("Previous") }
                if (session.currentIndex < session.questions.lastIndex) {
                    Button(
                        onClick = { onJumpQuestion(session.currentIndex + 1) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                    ) { Text("Next") }
                } else {
                    Button(
                        onClick = onSubmit,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SfSuccessGreen)
                    ) { Text("Submit Test") }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
            ) {
                Text("Submit Mock Test Now")
            }
        }
    }
}

@Composable
private fun SmartRevisionView(
    uiState: MainUiState,
    onSelectMcqAnswer: (McqEntity, Int) -> Unit,
    onToggleMcqBookmark: (McqEntity) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val dueQueue = uiState.dueForSpacedRepetition
    val wrongList = uiState.wrongMcqsForRevision
    val weakTopics = uiState.weakTopics

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SfLavenderStart,
                border = BorderStroke(1.dp, SfLavenderBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Spaced Repetition & Smart Revision",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Intervals: 1-Day (Wrong) • 7-Day • 15-Day • 30-Day Mastery",
                        style = MaterialTheme.typography.bodySmall,
                        color = SfDeepPurple
                    )
                    Text(
                        "Due for Review: ${dueQueue.size} • Wrong Collection: ${wrongList.size} • Notes: ${uiState.userNotes.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SfRoyalPurple
                    )
                }
            }
        }

        if (weakTopics.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Weak Topic Detection", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        weakTopics.take(4).forEach { (topic, misses) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(topic, style = MaterialTheme.typography.bodySmall)
                                Text("$misses wrong", style = MaterialTheme.typography.labelMedium, color = SfErrorRed)
                            }
                        }
                    }
                }
            }
        }

        if (uiState.userNotes.isNotEmpty()) {
            item {
                Text("Personal Revision Notes", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
            items(uiState.userNotes, key = { "un_${it.id}" }) { note ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(note.body, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete note", tint = SfErrorRed)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Revision Queue (${dueQueue.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        if (dueQueue.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = SfRoyalPurple)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Practice MCQs or Mock Tests — wrong answers & spaced repetition items will appear here automatically.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            itemsIndexed(dueQueue, key = { _, m -> "rev_${m.id}" }) { idx, mcq ->
                McqCard(
                    index = idx + 1,
                    mcq = mcq,
                    languageMode = uiState.languageMode,
                    onSelectOption = { opt -> onSelectMcqAnswer(mcq, opt) },
                    onToggleBookmark = { onToggleMcqBookmark(mcq) }
                )
            }
        }
    }
}
