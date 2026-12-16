package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ArticleEntity
import com.example.data.model.LanguageMode
import com.example.data.model.MainTab
import com.example.data.model.NewsCategory
import com.example.ui.MainUiState
import com.example.ui.PracticeSubTab
import com.example.ui.ProfileDestination
import com.example.ui.StudySubTab
import com.example.ui.components.SfHeroBanner
import com.example.ui.components.formatFriendlyDate
import com.example.ui.theme.HindFamily
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import com.example.ui.theme.SfSuccessGreen

@Composable
fun HomeDashboardScreen(
    uiState: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onSyncLatest: () -> Unit,
    onOpenArticle: (String) -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    onNavigateCategoryAffairs: (NewsCategory?) -> Unit,
    onOpenPracticeSub: (PracticeSubTab) -> Unit,
    onOpenStudySub: (StudySubTab) -> Unit,
    onOpenBookmarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recommended = uiState.examRecommendedArticles
    val continueArticle = uiState.continueReadingArticle

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "home_search") {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = {
                    onSearchQueryChange(it)
                    if (it.isNotBlank()) onNavigateTab(MainTab.CURRENT_AFFAIRS)
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                placeholder = { Text("Search news, Bihar GK, MCQs, topics...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        item(key = "home_hero") {
            SfHeroBanner(
                targetExam = uiState.preferences.targetExam,
                studyStreak = uiState.preferences.studyStreak,
                lastSyncedTimestamp = uiState.preferences.lastSyncedTimestamp,
                lastSyncSummary = uiState.preferences.lastSyncSummary,
                isSyncing = uiState.isSyncing,
                onSyncLatest = onSyncLatest
            )
        }

        // Learning Progress & Analytics Row
        item(key = "home_stats") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatMetricBox(
                            label = "Questions",
                            value = "${uiState.totalAttemptedMcqs}",
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricBox(
                            label = "Accuracy",
                            value = "${uiState.overallAccuracyPercent}%",
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricBox(
                            label = "Saved",
                            value = "${uiState.totalBookmarkCount}",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenBookmarks
                        )
                        StatMetricBox(
                            label = "Progress",
                            value = "${uiState.readProgressPercent}%",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (uiState.readProgressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SfRoyalPurple,
                        trackColor = SfLavenderStart
                    )
                }
            }
        }

        // Quick Module Shortcuts (3x3 compact grid covering all dashboard cards)
        item(key = "home_quick_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Exam Preparation Hub",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                val tiles = listOf(
                    DashboardTile("Today's News", Icons.Filled.Newspaper) { onNavigateCategoryAffairs(null) },
                    DashboardTile("Daily Quiz", Icons.Filled.Quiz) { onOpenPracticeSub(PracticeSubTab.DAILY_MCQ) },
                    DashboardTile("Bihar Special", Icons.Filled.LocationCity) { onOpenStudySub(StudySubTab.BIHAR_SPECIAL) },
                    DashboardTile("National", Icons.Filled.Flag) { onNavigateCategoryAffairs(NewsCategory.NATIONAL) },
                    DashboardTile("International", Icons.Filled.Public) { onNavigateCategoryAffairs(NewsCategory.INTERNATIONAL) },
                    DashboardTile("One-Liners", Icons.Filled.Bolt) { onOpenStudySub(StudySubTab.ONE_LINERS) },
                    DashboardTile("Monthly PDF", Icons.Filled.MenuBook) { onOpenStudySub(StudySubTab.MONTHLY_PDF) },
                    DashboardTile("Mock Tests", Icons.Filled.Assignment) { onOpenPracticeSub(PracticeSubTab.MOCK_TEST) },
                    DashboardTile("Audio Brief", Icons.Filled.Headphones) { onOpenStudySub(StudySubTab.AUDIO) }
                )
                tiles.chunked(3).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                                onClick = tile.onClick,
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.label,
                                        tint = SfRoyalPurple,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = tile.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Continue Reading Card
        if (continueArticle != null) {
            item(key = "continue_reading") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    onClick = { onOpenArticle(continueArticle.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = SfLavenderStart.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, SfRoyalPurple.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CONTINUE READING",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SfRoyalPurple
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (uiState.languageMode == LanguageMode.HINDI) {
                                    continueArticle.titleHi
                                } else {
                                    continueArticle.titleEn
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Continue reading",
                            tint = SfRoyalPurple
                        )
                    }
                }
            }
        }

        // Personalized Recommended For Target Exam
        item(key = "recommended_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "For ${uiState.preferences.targetExam.label}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = { onNavigateTab(MainTab.CURRENT_AFFAIRS) }) {
                    Text("View All")
                }
            }
        }

        item(key = "recommended_carousel") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(recommended.take(5), key = { "rec_${it.id}" }) { article ->
                    DashboardArticlePreviewCard(
                        article = article,
                        languageMode = uiState.languageMode,
                        onClick = { onOpenArticle(article.id) }
                    )
                }
            }
        }

        // Recently Added / Bookmarked Footer Card
        item(key = "bookmarked_summary") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
                onClick = onOpenBookmarks,
                shape = RoundedCornerShape(14.dp),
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = SfRoyalPurple)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Bookmarked Study Vault",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${uiState.bookmarkedArticles.size} articles • ${uiState.bookmarkedMcqs.size} MCQs saved offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.labelLarge,
                        color = SfRoyalPurple
                    )
                }
            }
        }
    }
}

private data class DashboardTile(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun StatMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = if (onClick != null) {
            modifier.clickable { onClick() }
        } else {
            modifier
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = SfRoyalPurple
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DashboardArticlePreviewCard(
    article: ArticleEntity,
    languageMode: LanguageMode,
    onClick: () -> Unit
) {
    val cat = NewsCategory.fromKey(article.category)
    Surface(
        modifier = Modifier
            .width(276.dp)
            .minimumInteractiveComponentSize(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(6.dp), color = SfLavenderStart) {
                    Text(
                        text = cat.shortLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SfRoyalPurple,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatFriendlyDate(article.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = SfSuccessGreen,
                    maxLines = 1
                )
            }
            Text(
                text = if (languageMode == LanguageMode.HINDI) article.titleHi else article.titleEn,
                style = if (languageMode == LanguageMode.HINDI) {
                    MaterialTheme.typography.titleSmall.copy(
                        fontFamily = HindFamily,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 21.sp
                    )
                } else {
                    MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp
                    )
                },
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = article.sourceName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
