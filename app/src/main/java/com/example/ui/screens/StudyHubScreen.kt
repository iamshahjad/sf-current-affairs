package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ArticleEntity
import com.example.data.local.BiharSpecialNoteEntity
import com.example.data.local.MonthlyMagazineEntity
import com.example.data.local.OneLinerEntity
import com.example.data.model.LanguageMode
import com.example.data.model.NewsCategory
import com.example.ui.MainUiState
import com.example.ui.StudySubTab
import com.example.ui.components.formatFriendlyDate
import com.example.ui.theme.HindFamily
import com.example.ui.theme.SfAmberContainer
import com.example.ui.theme.SfDeepPurple
import com.example.ui.theme.SfLavenderBorder
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import com.example.ui.theme.SfSuccessGreen
import com.example.util.OfflinePdfGenerator
import java.io.File

@Composable
fun StudyHubScreen(
    uiState: MainUiState,
    onSelectSubTab: (StudySubTab) -> Unit,
    onToggleShowHindiOneLiners: () -> Unit,
    onToggleOneLinerBookmark: (OneLinerEntity) -> Unit,
    onToggleBiharBookmark: (BiharSpecialNoteEntity) -> Unit,
    onOpenArticle: (String) -> Unit,
    onDownloadMagazinePdf: (MonthlyMagazineEntity, Boolean) -> Unit,
    onPlayAudio: (ArticleEntity, Boolean) -> Unit,
    onDownloadAudio: (ArticleEntity, Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onSetAudioSpeed: (Float) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = uiState.studySubTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SfRoyalPurple
        ) {
            StudySubTab.entries.forEach { tab ->
                Tab(
                    selected = uiState.studySubTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    text = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (uiState.studySubTab) {
            StudySubTab.BIHAR_SPECIAL -> {
                BiharSpecialView(
                    uiState = uiState,
                    onToggleBookmark = onToggleBiharBookmark,
                    onOpenArticle = onOpenArticle
                )
            }

            StudySubTab.ONE_LINERS -> {
                OneLinersContent(
                    uiState = uiState,
                    onToggleShowHindi = onToggleShowHindiOneLiners,
                    onToggleBookmark = onToggleOneLinerBookmark,
                    onCopiedMessage = onShowMessage
                )
            }

            StudySubTab.MONTHLY_PDF -> {
                MonthlyPdfView(
                    uiState = uiState,
                    onDownloadPdf = onDownloadMagazinePdf,
                    onShowMessage = onShowMessage
                )
            }

            StudySubTab.AUDIO -> {
                AudioBriefingsView(
                    uiState = uiState,
                    onPlayAudio = onPlayAudio,
                    onDownloadAudio = onDownloadAudio,
                    onStopAudio = onStopAudio,
                    onSetSpeed = onSetAudioSpeed
                )
            }
        }
    }
}

@Composable
private fun BiharSpecialView(
    uiState: MainUiState,
    onToggleBookmark: (BiharSpecialNoteEntity) -> Unit,
    onOpenArticle: (String) -> Unit
) {
    var selectedSection by remember { mutableStateOf("All") }
    val sections = listOf("All") + uiState.biharNotes.map { it.section }.distinct()
    val filteredNotes = if (selectedSection == "All") {
        uiState.biharNotes
    } else {
        uiState.biharNotes.filter { it.section == selectedSection }
    }
    val biharArticles = uiState.publishedArticles.filter {
        it.category == NewsCategory.STATE_GK.name || it.examTags.contains("BPSC", ignoreCase = true)
    }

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationCity, contentDescription = null, tint = SfRoyalPurple, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Bihar Special (BPSC / BSSC / Bihar Police / STET)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Schemes, Budget, Economic Survey, Districts, History & Culture",
                            style = MaterialTheme.typography.bodySmall,
                            color = SfDeepPurple
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections) { sec ->
                    val selected = sec == selectedSection
                    Surface(
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        onClick = { selectedSection = sec },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) SfRoyalPurple else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) SfRoyalPurple else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = sec,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(filteredNotes, key = { it.id }) { note ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = SfLavenderStart) {
                            Text(
                                note.section,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SfRoyalPurple
                            )
                        }
                        IconButton(onClick = { onToggleBookmark(note) }) {
                            Icon(
                                imageVector = if (note.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark Bihar Note",
                                tint = if (note.isBookmarked) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (uiState.languageMode != LanguageMode.HINDI) {
                        Text(note.titleEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(note.contentEn, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (uiState.languageMode != LanguageMode.ENGLISH) {
                        Text(
                            note.titleHi,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = HindFamily, fontWeight = FontWeight.Bold),
                            color = SfDeepPurple
                        )
                        Text(
                            note.contentHi,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = HindFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (biharArticles.isNotEmpty()) {
            item {
                Text(
                    "Recent Bihar & BPSC News",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SfRoyalPurple
                )
            }
            items(biharArticles, key = { "br_art_${it.id}" }) { art ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    onClick = { onOpenArticle(art.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(art.titleEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(art.titleHi, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = HindFamily), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun OneLinersContent(
    uiState: MainUiState,
    onToggleShowHindi: () -> Unit,
    onToggleBookmark: (OneLinerEntity) -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    val oneLiners = uiState.filteredOneLiners
    val showHindi = uiState.showHindiOneLiners && uiState.languageMode != LanguageMode.ENGLISH
    val showEnglish = uiState.languageMode != LanguageMode.HINDI
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SfLavenderStart,
                border = BorderStroke(1.dp, SfLavenderBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Quick Revision One-Liners", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("${oneLiners.size} crisp facts cached offline", style = MaterialTheme.typography.bodySmall, color = SfDeepPurple)
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_hindi_one_liners"),
                        onClick = onToggleShowHindi,
                        shape = RoundedCornerShape(20.dp),
                        color = if (uiState.showHindiOneLiners) SfRoyalPurple else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SfRoyalPurple)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (uiState.showHindiOneLiners) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null,
                                tint = if (uiState.showHindiOneLiners) Color.White else SfRoyalPurple,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.showHindiOneLiners) "Hide हिंदी" else "Show हिंदी",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (uiState.showHindiOneLiners) Color.White else SfRoyalPurple
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(oneLiners, key = { _, item -> item.id }) { index, item ->
            val category = NewsCategory.fromKey(item.category)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = SfLavenderStart) {
                                Text(
                                    text = String.format("%02d", index + 1),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SfRoyalPurple
                                )
                            }
                            Text("${category.shortLabel} • ${formatFriendlyDate(item.date)}", style = MaterialTheme.typography.labelSmall)
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    val copyText = buildString {
                                        if (showEnglish) append(item.textEn)
                                        if (showHindi && item.textHi.isNotBlank()) {
                                            if (isNotEmpty()) append("\n")
                                            append(item.textHi)
                                        }
                                    }
                                    clipboard.setText(AnnotatedString(copyText))
                                    onCopiedMessage("One-liner copied")
                                }
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { onToggleBookmark(item) }) {
                                Icon(
                                    imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (item.isBookmarked) SfRoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                    if (showEnglish) {
                        Text(item.textEn, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                    }
                    AnimatedVisibility(
                        visible = showHindi || uiState.languageMode == LanguageMode.HINDI,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Text(
                            text = item.textHi,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = HindFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyPdfView(
    uiState: MainUiState,
    onDownloadPdf: (MonthlyMagazineEntity, Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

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
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = SfRoyalPurple, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Monthly Current Affairs & Offline PDFs", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("Generate & read bilingual PDF digests offline anytime", style = MaterialTheme.typography.bodySmall, color = SfDeepPurple)
                    }
                }
            }
        }

        items(uiState.monthlyMagazines, key = { it.id }) { mag ->
            val enExists = mag.localPdfPathEn?.let { File(it).exists() } == true
            val hiExists = mag.localPdfPathHi?.let { File(it).exists() } == true
            val lockedByPremium = mag.isPremium && !uiState.preferences.isPremiumUnlocked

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
                        Text(mag.monthLabel, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SfRoyalPurple)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (mag.isPremium) SfAmberContainer else SfLavenderStart
                        ) {
                            Text(
                                text = if (lockedByPremium) "PRO ARCHIVE" else "FREE OFFLINE",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (mag.isPremium) Color(0xFF92400E) else SfRoyalPurple
                            )
                        }
                    }
                    Text(
                        if (uiState.languageMode == LanguageMode.HINDI) mag.titleHi else mag.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        if (uiState.languageMode == LanguageMode.HINDI) mag.highlightsHi else mag.highlightsEn,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Events Timeline", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SfRoyalPurple)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(mag.timelineItems, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        "${mag.articleCount} Articles • ${mag.mcqCount} MCQs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (enExists) {
                            Button(
                                onClick = {
                                    val opened = OfflinePdfGenerator.openPdfExternally(context, File(mag.localPdfPathEn!!))
                                    if (!opened) onShowMessage("Saved at: ${mag.localPdfPathEn}")
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SfSuccessGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open EN PDF", maxLines = 1)
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (lockedByPremium) onShowMessage("Enable Premium Preview in Profile to unlock older archive PDFs")
                                    else onDownloadPdf(mag, false)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("English PDF", maxLines = 1)
                            }
                        }

                        if (hiExists) {
                            OutlinedButton(
                                onClick = {
                                    val opened = OfflinePdfGenerator.openPdfExternally(context, File(mag.localPdfPathHi!!))
                                    if (!opened) onShowMessage("Saved at: ${mag.localPdfPathHi}")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open हिंदी", maxLines = 1)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    if (lockedByPremium) onShowMessage("Enable Premium Preview in Profile to unlock older archive PDFs")
                                    else onDownloadPdf(mag, true)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("हिंदी PDF", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioBriefingsView(
    uiState: MainUiState,
    onPlayAudio: (ArticleEntity, Boolean) -> Unit,
    onDownloadAudio: (ArticleEntity, Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onSetSpeed: (Float) -> Unit
) {
    val audio = uiState.audioState
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Headphones, contentDescription = null, tint = SfRoyalPurple)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (audio.isPlaying) "Playing: ${audio.currentTitle}" else "Audio Current Affairs",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                                Text(
                                    text = audio.statusMessage ?: "Hindi & English TTS + Offline WAV Download",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SfDeepPurple
                                )
                            }
                        }
                        if (audio.isPlaying) {
                            IconButton(onClick = onStopAudio) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop Audio", tint = SfRoyalPurple)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Speed:", style = MaterialTheme.typography.labelMedium)
                        speeds.forEach { sp ->
                            val active = audio.speed == sp
                            Surface(
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                onClick = { onSetSpeed(sp) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) SfRoyalPurple else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${sp}x",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        items(uiState.publishedArticles, key = { "aud_${it.id}" }) { article ->
            val hasOfflineEn = "${article.id}_en" in audio.downloadedIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(article.titleEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(article.titleHi, style = MaterialTheme.typography.bodySmall.copy(fontFamily = HindFamily), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onPlayAudio(article, false) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("EN", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onPlayAudio(article, true) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("हिंदी", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onDownloadAudio(article, false) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = "Save Offline Audio", modifier = Modifier.size(16.dp))
                            if (hasOfflineEn) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Saved", style = MaterialTheme.typography.labelSmall, color = SfSuccessGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}
