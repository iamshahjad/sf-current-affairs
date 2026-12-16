package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ArticleEntity
import com.example.data.local.McqEntity
import com.example.data.model.LanguageMode
import com.example.data.model.NewsCategory
import com.example.data.preferences.FontScalePreset
import com.example.ui.AiTaskState
import com.example.ui.MainUiState
import com.example.ui.components.DateSelectorStrip
import com.example.ui.components.formatFriendlyDate
import com.example.ui.theme.HindFamily
import com.example.ui.theme.SfErrorRed
import com.example.ui.theme.SfInfoBlue
import com.example.ui.theme.SfInfoContainer
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple

@Composable
fun CurrentAffairsScreen(
    uiState: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectDate: (String?) -> Unit,
    onSelectCategory: (NewsCategory?) -> Unit,
    onOpenArticle: (String?) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    onPlayAudio: (ArticleEntity, Boolean) -> Unit,
    onSaveNote: (String, String, String?) -> Unit,
    onAskAiTutor: (String, String, Boolean) -> Unit,
    onSelectLinkedMcqAnswer: (McqEntity, Int) -> Unit,
    onToggleMcqBookmark: (McqEntity) -> Unit,
    onStepFontDown: () -> Unit,
    onStepFontUp: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val opened = uiState.openedArticle
    if (opened != null) {
        BackHandler { onOpenArticle(null) }
        val linkedMcqs = uiState.publishedMcqs.filter { it.articleId == opened.id }
        val existingNote = uiState.userNotes.firstOrNull { it.articleId == opened.id }
        ArticleDetailScreen(
            article = opened,
            linkedMcqs = linkedMcqs,
            languageMode = uiState.languageMode,
            fontScalePreset = uiState.preferences.fontScalePreset,
            aiTutorState = uiState.aiTutorState,
            existingNoteBody = existingNote?.body.orEmpty(),
            onBack = { onOpenArticle(null) },
            onToggleBookmark = { onToggleBookmark(opened) },
            onPlayAudio = { hindi -> onPlayAudio(opened, hindi) },
            onSaveNote = { body -> onSaveNote(opened.titleEn, body, opened.id) },
            onAskAiTutor = { question ->
                onAskAiTutor(
                    "${opened.titleEn}\n${opened.summaryPointsEn}\n${opened.backgroundEn}",
                    question,
                    uiState.languageMode == LanguageMode.HINDI
                )
            },
            onSelectMcqAnswer = onSelectLinkedMcqAnswer,
            onToggleMcqBookmark = onToggleMcqBookmark,
            onStepFontDown = onStepFontDown,
            onStepFontUp = onStepFontUp,
            onShowMessage = onShowMessage,
            modifier = modifier
        )
        return
    }

    var inspectedSourceArticle by remember { mutableStateOf<ArticleEntity?>(null) }
    val articles = uiState.filteredArticles

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "ca_search") {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                placeholder = { Text("Search 16 categories, exam tags, facts...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        item(key = "ca_dates") {
            DateSelectorStrip(
                dates = uiState.availableDates,
                selectedDate = uiState.selectedDate,
                onSelectDate = onSelectDate
            )
        }

        item(key = "ca_categories_16") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "cat_all") {
                    CategoryFilterChip(
                        label = "All (${uiState.publishedArticles.size})",
                        isSelected = uiState.selectedCategory == null,
                        onClick = { onSelectCategory(null) }
                    )
                }
                items(NewsCategory.entries, key = { it.name }) { cat ->
                    CategoryFilterChip(
                        label = if (uiState.languageMode == LanguageMode.HINDI) cat.titleHi else cat.titleEn,
                        isSelected = uiState.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) }
                    )
                }
            }
        }

        if (articles.isEmpty()) {
            item(key = "ca_empty") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Newspaper,
                            contentDescription = null,
                            tint = SfRoyalPurple,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No articles found", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Clear search or choose another category.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(articles, key = { it.id }) { article ->
                NewsArticleCard(
                    article = article,
                    languageMode = uiState.languageMode,
                    onOpenDetail = { onOpenArticle(article.id) },
                    onToggleBookmark = { onToggleBookmark(article) },
                    onInspectSource = { inspectedSourceArticle = article },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    inspectedSourceArticle?.let { article ->
        VerifiedSourceDialog(
            article = article,
            onDismiss = { inspectedSourceArticle = null },
            onCopied = { onShowMessage("Source URL copied to clipboard") }
        )
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.minimumInteractiveComponentSize(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) SfRoyalPurple else MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NewsArticleCard(
    article: ArticleEntity,
    languageMode: LanguageMode,
    onToggleBookmark: () -> Unit,
    onInspectSource: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenDetail: (() -> Unit)? = null
) {
    var expandedNotes by remember { mutableStateOf(false) }
    val category = NewsCategory.fromKey(article.category)
    val context = LocalContext.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onOpenDetail != null) Modifier.clickable { onOpenDetail() } else Modifier
            )
            .testTag("article_card_${article.id}"),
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
                    Surface(shape = RoundedCornerShape(8.dp), color = SfLavenderStart) {
                        Text(
                            text = if (languageMode == LanguageMode.HINDI) category.titleHi else category.shortLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = SfRoyalPurple
                        )
                    }
                    Text(
                        text = formatFriendlyDate(article.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val shareText = "${article.titleEn}\n${article.titleHi}\n\n${article.summaryPointsEn}\nSource: ${article.sourceName} (${article.sourceUrl})"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Current Affairs"))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share article",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_article_${article.id}")
                    ) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark article",
                            tint = if (article.isBookmarked) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (languageMode == LanguageMode.ENGLISH || languageMode == LanguageMode.BOTH) {
                Text(
                    text = article.titleEn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (languageMode == LanguageMode.HINDI || languageMode == LanguageMode.BOTH) {
                if (languageMode == LanguageMode.BOTH) Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = article.titleHi,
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

            Spacer(modifier = Modifier.height(8.dp))

            if (languageMode == LanguageMode.ENGLISH || languageMode == LanguageMode.BOTH) {
                BulletPointsList(points = article.bulletsEn(), isHindi = false)
            }
            if (languageMode == LanguageMode.HINDI || languageMode == LanguageMode.BOTH) {
                if (languageMode == LanguageMode.BOTH && article.bulletsHi().isNotEmpty()) {
                    Spacer(modifier = Modifier.height(5.dp))
                }
                BulletPointsList(points = article.bulletsHi(), isHindi = true)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("verified_source_${article.id}"),
                    onClick = onInspectSource,
                    shape = RoundedCornerShape(10.dp),
                    color = SfInfoContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, SfInfoBlue.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified Source",
                                tint = SfInfoBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = article.sourceName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SfInfoBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = "Inspect source",
                            tint = SfInfoBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (onOpenDetail != null) {
                    OutlinedButton(
                        onClick = onOpenDetail,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Full Notes", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (onOpenDetail == null && (article.detailedNotesEn.isNotBlank() || article.staticGkEn.isNotBlank())) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { expandedNotes = !expandedNotes }
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Exam Focus & Static GK", style = MaterialTheme.typography.labelLarge, color = SfRoyalPurple)
                            Icon(
                                imageVector = if (expandedNotes) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = SfRoyalPurple
                            )
                        }
                        AnimatedVisibility(visible = expandedNotes) {
                            Text(
                                text = "${article.detailedNotesEn}\n${article.staticGkEn}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArticleDetailScreen(
    article: ArticleEntity,
    linkedMcqs: List<McqEntity>,
    languageMode: LanguageMode,
    fontScalePreset: FontScalePreset,
    aiTutorState: AiTaskState,
    existingNoteBody: String,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPlayAudio: (Boolean) -> Unit,
    onSaveNote: (String) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onSelectMcqAnswer: (McqEntity, Int) -> Unit,
    onToggleMcqBookmark: (McqEntity) -> Unit,
    onStepFontDown: () -> Unit,
    onStepFontUp: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSourceDialog by remember { mutableStateOf(false) }
    var noteDraft by remember(article.id, existingNoteBody) { mutableStateOf(existingNoteBody) }
    var tutorQuestion by remember { mutableStateOf("") }
    val showEn = languageMode != LanguageMode.HINDI
    val showHi = languageMode != LanguageMode.ENGLISH

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("article_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Detailed Exam Brief",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onStepFontDown,
                        enabled = fontScalePreset != FontScalePreset.NORMAL,
                        modifier = Modifier.testTag("article_font_decrease")
                    ) {
                        Text(
                            text = "A-",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (fontScalePreset != FontScalePreset.NORMAL) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onStepFontUp,
                        enabled = fontScalePreset != FontScalePreset.EXTRA_LARGE,
                        modifier = Modifier.testTag("article_font_increase")
                    ) {
                        Text(
                            text = "A+",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (fontScalePreset != FontScalePreset.EXTRA_LARGE) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onPlayAudio(languageMode == LanguageMode.HINDI) }) {
                        Icon(Icons.Filled.Headphones, contentDescription = "Listen Audio", tint = SfRoyalPurple)
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = SfRoyalPurple
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${NewsCategory.fromKey(article.category).titleEn} • ${article.date}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SfRoyalPurple
                        )
                        Text(
                            text = if (article.isAiGenerated) "Reviewed AI Draft" else "Verified Fact",
                            style = MaterialTheme.typography.labelSmall,
                            color = SfInfoBlue
                        )
                    }
                    if (showEn) {
                        Text(article.titleEn, style = MaterialTheme.typography.titleLarge)
                    }
                    if (showHi) {
                        Text(
                            article.titleHi,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        article.examTagList().forEach { tag ->
                            Surface(shape = RoundedCornerShape(6.dp), color = SfLavenderStart) {
                                Text(
                                    tag,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SfRoyalPurple
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            DetailSectionCard(
                title = "News Summary & Why in News?",
                bodyEn = "${article.whyInNewsEn}\n${article.summaryPointsEn}".trim(),
                bodyHi = "${article.whyInNewsHi}\n${article.summaryPointsHi}".trim(),
                showEn = showEn,
                showHi = showHi
            )
        }

        item {
            DetailSectionCard(
                title = "Background & Detailed Explanation",
                bodyEn = "${article.backgroundEn}\n\n${article.detailedNotesEn}".trim(),
                bodyHi = "${article.backgroundHi}\n\n${article.detailedNotesHi}".trim(),
                showEn = showEn,
                showHi = showHi
            )
        }

        item {
            DetailSectionCard(
                title = "Important Facts & Related Static GK",
                bodyEn = "Facts: ${article.importantFactsEn}\nStatic GK: ${article.staticGkEn}\nPersonalities: ${article.personalities}\nLocations: ${article.locations}\nSchemes: ${article.relatedSchemes}",
                bodyHi = "तथ्य: ${article.importantFactsHi}\nस्टैटिक GK: ${article.staticGkHi}",
                showEn = showEn,
                showHi = showHi
            )
        }

        // Verified Source & Share
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showSourceDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SfInfoBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Source: ${article.sourceName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${article.titleEn}\n${article.summaryPointsEn}\nSource: ${article.sourceUrl}")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Article"))
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
            }
        }

        // Gemini AI Exam Tutor
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SfLavenderStart.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, SfRoyalPurple.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SfRoyalPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask AI Exam Tutor (Gemini)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SfRoyalPurple)
                    }
                    OutlinedTextField(
                        value = tutorQuestion,
                        onValueChange = { tutorQuestion = it },
                        placeholder = { Text("Ask Prelims/Mains angle or Hindi summary...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val q = tutorQuestion.ifBlank { "Give a 3-point UPSC/BPSC Prelims & Mains takeaway for this news." }
                                onAskAiTutor(q)
                            },
                            enabled = aiTutorState !is AiTaskState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (aiTutorState is AiTaskState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text("Ask Tutor")
                        }
                    }
                    when (aiTutorState) {
                        is AiTaskState.Streaming -> Text(aiTutorState.text, style = MaterialTheme.typography.bodyMedium)
                        is AiTaskState.Success -> Text(aiTutorState.message, style = MaterialTheme.typography.bodyMedium)
                        is AiTaskState.Error -> Text(aiTutorState.message, style = MaterialTheme.typography.bodySmall, color = SfErrorRed)
                        else -> Unit
                    }
                }
            }
        }

        // Personal Study Note
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Personal Revision Note", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = { Text("Write your own mnemonics or exam notes offline...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveNote(noteDraft) },
                        colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Note Offline")
                    }
                }
            }
        }

        if (linkedMcqs.isNotEmpty()) {
            item {
                Text("Related Exam MCQs (${linkedMcqs.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
            items(linkedMcqs, key = { "linked_${it.id}" }) { mcq ->
                McqCard(
                    index = 1,
                    mcq = mcq,
                    languageMode = languageMode,
                    onSelectOption = { opt -> onSelectMcqAnswer(mcq, opt) },
                    onToggleBookmark = { onToggleMcqBookmark(mcq) }
                )
            }
        }
    }

    if (showSourceDialog) {
        VerifiedSourceDialog(
            article = article,
            onDismiss = { showSourceDialog = false },
            onCopied = { onShowMessage("Source URL copied") }
        )
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    bodyEn: String,
    bodyHi: String,
    showEn: Boolean,
    showHi: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SfRoyalPurple)
            if (showEn && bodyEn.isNotBlank()) {
                Text(bodyEn, style = MaterialTheme.typography.bodyLarge)
            }
            if (showHi && bodyHi.isNotBlank()) {
                Text(
                    bodyHi,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = HindFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BulletPointsList(points: List<String>, isHindi: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        points.forEach { point ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(SfRoyalPurple)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = point,
                    style = if (isHindi) MaterialTheme.typography.bodyMedium.copy(fontFamily = HindFamily) else MaterialTheme.typography.bodyMedium,
                    color = if (isHindi) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun VerifiedSourceDialog(
    article: ArticleEntity,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Verified, contentDescription = null, tint = SfInfoBlue) },
        title = { Text("Verified Source") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(article.sourceName, style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = article.sourceUrl.ifBlank { "No URL provided" },
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = SfInfoBlue
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (article.sourceUrl.startsWith("http")) {
                        runCatching { uriHandler.openUri(article.sourceUrl) }
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
            ) { Text("Open Link") }
        },
        dismissButton = {
            Row {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(article.sourceUrl))
                        onCopied()
                        onDismiss()
                    }
                ) { Text("Copy") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
