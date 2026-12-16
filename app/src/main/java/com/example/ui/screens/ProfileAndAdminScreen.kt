package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.ArticleEntity
import com.example.data.local.McqEntity
import com.example.data.local.OneLinerEntity
import com.example.data.model.TargetExam
import com.example.data.preferences.FontScalePreset
import com.example.data.preferences.UserPreferences
import com.example.ui.AiTaskState
import com.example.ui.MainUiState
import com.example.ui.ProfileDestination
import com.example.ui.theme.SfAmberContainer
import com.example.ui.theme.SfErrorRed
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import com.example.ui.theme.SfSuccessGreen
import com.example.util.NotificationHelper

@Composable
fun ProfileAndAdminScreen(
    uiState: MainUiState,
    onNavigate: (ProfileDestination) -> Unit,
    onSelectExam: (TargetExam) -> Unit,
    onSelectFontScale: (FontScalePreset) -> Unit,
    onLogout: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleBackgroundSync: (Boolean) -> Unit,
    onUpdateNotificationPref: (String, Boolean) -> Unit,
    onTogglePremium: (Boolean) -> Unit,
    onUpdateFeedUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onImportJson: (String) -> Unit,
    onToggleArticleBookmark: (ArticleEntity) -> Unit,
    onToggleMcqBookmark: (McqEntity) -> Unit,
    onToggleOneLinerBookmark: (OneLinerEntity) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onLockAdmin: () -> Unit,
    onUpdatePin: (String) -> Unit,
    onGenerateAiDraft: (String, String, String) -> Unit,
    onRunAiQualityAudit: (ArticleEntity) -> Unit,
    onClearQualityReport: () -> Unit,
    onApproveArticle: (ArticleEntity) -> Unit,
    onRejectArticle: (String) -> Unit,
    onApproveMcq: (McqEntity) -> Unit,
    onRejectMcq: (String) -> Unit,
    onApproveOneLiner: (OneLinerEntity) -> Unit,
    onRejectOneLiner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPinDialog by remember { mutableStateOf(false) }

    when (uiState.profileDestination) {
        ProfileDestination.MENU -> {
            ProfileMenuContent(
                uiState = uiState,
                onOpenBookmarks = { onNavigate(ProfileDestination.BOOKMARKS) },
                onOpenAdmin = {
                    if (uiState.isAdminUnlocked) onNavigate(ProfileDestination.ADMIN_PANEL)
                    else showPinDialog = true
                },
                onSelectExam = onSelectExam,
                onSelectFontScale = onSelectFontScale,
                onLogout = onLogout,
                onToggleDarkMode = onToggleDarkMode,
                onToggleBackgroundSync = onToggleBackgroundSync,
                onUpdateNotificationPref = onUpdateNotificationPref,
                onTogglePremium = onTogglePremium,
                onUpdateFeedUrl = onUpdateFeedUrl,
                onSyncNow = onSyncNow,
                onImportJson = onImportJson,
                modifier = modifier
            )
        }

        ProfileDestination.BOOKMARKS -> {
            BackHandler { onNavigate(ProfileDestination.MENU) }
            BookmarksContent(
                uiState = uiState,
                onBack = { onNavigate(ProfileDestination.MENU) },
                onToggleArticleBookmark = onToggleArticleBookmark,
                onToggleMcqBookmark = onToggleMcqBookmark,
                onToggleOneLinerBookmark = onToggleOneLinerBookmark,
                modifier = modifier
            )
        }

        ProfileDestination.ADMIN_PANEL -> {
            BackHandler { onNavigate(ProfileDestination.MENU) }
            AdminReviewPanelContent(
                uiState = uiState,
                onBack = { onNavigate(ProfileDestination.MENU) },
                onLock = onLockAdmin,
                onUpdatePin = onUpdatePin,
                onUpdateFeedUrl = onUpdateFeedUrl,
                onSyncNow = onSyncNow,
                onGenerateAiDraft = onGenerateAiDraft,
                onRunAiQualityAudit = onRunAiQualityAudit,
                onClearQualityReport = onClearQualityReport,
                onApproveArticle = onApproveArticle,
                onRejectArticle = onRejectArticle,
                onApproveMcq = onApproveMcq,
                onRejectMcq = onRejectMcq,
                onApproveOneLiner = onApproveOneLiner,
                onRejectOneLiner = onRejectOneLiner,
                modifier = modifier
            )
        }
    }

    if (showPinDialog) {
        AdminPinDialog(
            onDismiss = { showPinDialog = false },
            onSubmitPin = { entered ->
                val ok = onVerifyPin(entered)
                if (ok) showPinDialog = false
                ok
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileMenuContent(
    uiState: MainUiState,
    onOpenBookmarks: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSelectExam: (TargetExam) -> Unit,
    onSelectFontScale: (FontScalePreset) -> Unit,
    onLogout: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleBackgroundSync: (Boolean) -> Unit,
    onUpdateNotificationPref: (String, Boolean) -> Unit,
    onTogglePremium: (Boolean) -> Unit,
    onUpdateFeedUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onImportJson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var feedUrlInput by remember(uiState.preferences.feedUrl) { mutableStateOf(uiState.preferences.feedUrl) }
    var showJsonImporter by remember { mutableStateOf(false) }
    var jsonPayloadInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Logged-in Student Profile Card
        item(key = "student_account_card") {
            val studentName = uiState.preferences.userName.ifBlank { "Student" }
            val studentContact = uiState.preferences.userContact.ifBlank { "Offline Student Profile" }
            val methodBadge = when (uiState.preferences.loginMethod) {
                "GMAIL" -> "Gmail Account"
                "MOBILE" -> "Mobile Verified"
                else -> "Signed In"
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SfLavenderStart.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, SfRoyalPurple.copy(alpha = 0.28f)),
                modifier = Modifier.testTag("profile_student_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SfRoyalPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = studentName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = studentContact,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = methodBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SfRoyalPurple
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("profile_logout_button")
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = "Logout", modifier = Modifier.size(16.dp), tint = SfErrorRed)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Logout", color = SfErrorRed, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Target Exam Selection
        item(key = "exam_selector") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.School, contentDescription = null, tint = SfRoyalPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Target Competitive Exam", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TargetExam.entries.forEach { exam ->
                            val selected = uiState.preferences.targetExam == exam
                            Surface(
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                onClick = { onSelectExam(exam) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) SfRoyalPurple else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = exam.label,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reading Font Size Selector
        item(key = "font_size_selector") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FormatSize, contentDescription = null, tint = SfRoyalPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reading Font Size", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FontScalePreset.entries.forEach { preset ->
                            val selected = uiState.preferences.fontScalePreset == preset
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("font_scale_${preset.name.lowercase()}"),
                                onClick = { onSelectFontScale(preset) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) SfRoyalPurple else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) SfRoyalPurple else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(
                                    text = preset.label,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Saved Bookmarks Card
        item(key = "bookmarks_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("open_bookmarks_button"),
                onClick = onOpenBookmarks,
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
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SfLavenderStart),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = SfRoyalPurple)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Saved Bookmarks (${uiState.totalBookmarkCount})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "${uiState.bookmarkedArticles.size} News • ${uiState.bookmarkedMcqs.size} MCQs • ${uiState.bookmarkedOneLiners.size} One-Liners",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }

        // Appearance, Notifications & Modular Plan
        item(key = "prefs_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferences & Alerts", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    PreferenceToggleRow("Dark Mode", Icons.Filled.DarkMode, uiState.preferences.darkModeEnabled, onToggleDarkMode)
                    PreferenceToggleRow("WorkManager Background Sync", Icons.Filled.CloudSync, uiState.preferences.backgroundSyncEnabled, onToggleBackgroundSync)
                    PreferenceToggleRow("Today's Current Affairs Alerts", Icons.Filled.NotificationsActive, uiState.preferences.notifDailyCa) {
                        onUpdateNotificationPref("daily_ca", it)
                    }
                    PreferenceToggleRow("Daily Quiz & Revision Reminders", Icons.Filled.NotificationsActive, uiState.preferences.notifRevision) {
                        onUpdateNotificationPref("revision", it)
                    }
                    PreferenceToggleRow("Monthly Revision Archive", Icons.Filled.WorkspacePremium, uiState.preferences.isPremiumUnlocked, onTogglePremium)
                }
            }
        }

        // Sync & JSON Feed
        item(key = "sync_settings_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Backend / GitHub Actions JSON Sync", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(uiState.preferences.lastSyncSummary, style = MaterialTheme.typography.bodySmall, color = SfSuccessGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = feedUrlInput,
                        onValueChange = { feedUrlInput = it },
                        label = { Text("Public JSON Feed URL (HTTPS)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateFeedUrl(feedUrlInput) }, modifier = Modifier.weight(1f)) { Text("Save URL") }
                        Button(
                            onClick = onSyncNow,
                            enabled = !uiState.isSyncing,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                        ) { Text(if (uiState.isSyncing) "Syncing..." else "Sync Now") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showJsonImporter = !showJsonImporter }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Manual JSON Import (Offline Test)", style = MaterialTheme.typography.labelLarge, color = SfRoyalPurple)
                                Icon(if (showJsonImporter) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = SfRoyalPurple)
                            }
                            AnimatedVisibility(visible = showJsonImporter) {
                                Column(modifier = Modifier.padding(top = 8.dp)) {
                                    OutlinedTextField(
                                        value = jsonPayloadInput,
                                        onValueChange = { jsonPayloadInput = it },
                                        label = { Text("JSON Payload") },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { jsonPayloadInput = SAMPLE_AUTOMATION_JSON }) { Text("Load Sample") }
                                        Button(
                                            onClick = {
                                                if (jsonPayloadInput.isNotBlank()) {
                                                    onImportJson(jsonPayloadInput)
                                                    jsonPayloadInput = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                                        ) { Text("Import") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // PIN-Protected Admin & AI Workbench
        item(key = "admin_entry_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("open_admin_panel_button"),
                onClick = onOpenAdmin,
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
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SfRoyalPurple)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Admin Review Panel", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("PIN-protected content approval & feed settings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.totalPendingCount > 0) {
                            Surface(shape = RoundedCornerShape(10.dp), color = SfAmberContainer) {
                                Text(
                                    "${uiState.totalPendingCount} Pending",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF92400E)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Icon(Icons.Filled.Lock, contentDescription = "PIN Protected", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // About & Support Card (Bottom of Profile)
        item(key = "about_support_card") {
            val context = LocalContext.current
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.testTag("about_support_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = SfRoyalPurple, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("About & Support", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Developer: SF PDF TOOLS (Shahjad Ansari)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SupportLinkRow(
                        icon = Icons.Filled.Email,
                        label = "Support Email",
                        value = "support.sfpdftools@gmail.com",
                        testTag = "support_email_link",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support.sfpdftools@gmail.com"))
                                )
                            }.onFailure {
                                Toast.makeText(context, "No email app found", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    SupportLinkRow(
                        icon = Icons.Filled.Language,
                        label = "Official Website",
                        value = "https://sfpdftools.blogspot.com",
                        testTag = "official_website_link",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://sfpdftools.blogspot.com"))
                                )
                            }.onFailure {
                                Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    SupportLinkRow(
                        icon = Icons.Filled.PrivacyTip,
                        label = "Privacy Policy",
                        value = "https://sfpdftools.blogspot.com/p/privacy-policy.html",
                        testTag = "privacy_policy_link",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://sfpdftools.blogspot.com/p/privacy-policy.html"))
                                )
                            }.onFailure {
                                Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = SfRoyalPurple, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = SfRoyalPurple)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open $label", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = SfRoyalPurple, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun BookmarksContent(
    uiState: MainUiState,
    onBack: () -> Unit,
    onToggleArticleBookmark: (ArticleEntity) -> Unit,
    onToggleMcqBookmark: (McqEntity) -> Unit,
    onToggleOneLinerBookmark: (OneLinerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("bookmarks_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Saved Bookmarks (${uiState.totalBookmarkCount})", style = MaterialTheme.typography.titleLarge)
        }

        if (uiState.totalBookmarkCount == 0) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No saved bookmarks yet.", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.bookmarkedArticles, key = { "bm_art_${it.id}" }) { article ->
                    NewsArticleCard(
                        article = article,
                        languageMode = uiState.languageMode,
                        onToggleBookmark = { onToggleArticleBookmark(article) },
                        onInspectSource = {}
                    )
                }
                items(uiState.bookmarkedMcqs, key = { "bm_mcq_${it.id}" }) { mcq ->
                    McqCard(
                        index = 1,
                        mcq = mcq,
                        languageMode = uiState.languageMode,
                        onSelectOption = {},
                        onToggleBookmark = { onToggleMcqBookmark(mcq) }
                    )
                }
                items(uiState.bookmarkedOneLiners, key = { "bm_ol_${it.id}" }) { ol ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ol.textEn, style = MaterialTheme.typography.bodyMedium)
                                Text(ol.textHi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onToggleOneLinerBookmark(ol) }) {
                                Icon(Icons.Filled.Bookmark, contentDescription = "Remove bookmark", tint = SfRoyalPurple)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReviewPanelContent(
    uiState: MainUiState,
    onBack: () -> Unit,
    onLock: () -> Unit,
    onUpdatePin: (String) -> Unit,
    onUpdateFeedUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onGenerateAiDraft: (String, String, String) -> Unit,
    onRunAiQualityAudit: (ArticleEntity) -> Unit,
    onClearQualityReport: () -> Unit,
    onApproveArticle: (ArticleEntity) -> Unit,
    onRejectArticle: (String) -> Unit,
    onApproveMcq: (McqEntity) -> Unit,
    onRejectMcq: (String) -> Unit,
    onApproveOneLiner: (OneLinerEntity) -> Unit,
    onRejectOneLiner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasNotifPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasNotifPermission = granted
    }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var adminFeedUrlInput by remember(uiState.preferences.feedUrl) { mutableStateOf(uiState.preferences.feedUrl) }
    var aiTopicInput by remember { mutableStateOf("") }
    var aiSourceName by remember { mutableStateOf("PIB India") }
    var aiSourceUrl by remember { mutableStateOf("https://pib.gov.in/") }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Admin Review (${uiState.totalPendingCount})", style = MaterialTheme.typography.titleLarge)
            }
            Row {
                IconButton(onClick = { showChangePinDialog = true }) {
                    Icon(Icons.Filled.Key, contentDescription = "Change PIN", tint = SfRoyalPurple)
                }
                IconButton(onClick = onLock, modifier = Modifier.testTag("admin_lock_button")) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock Admin Panel")
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = SfLavenderStart
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Allow notifications for publish alerts", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text("Allow", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Gemini AI Content & MCQ Generator Card
            item(key = "gemini_draft_studio") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SfLavenderStart.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, SfRoyalPurple.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SfRoyalPurple)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Gemini AI Research & Draft Generator",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SfRoyalPurple
                            )
                        }
                        Text(
                            "Generates bilingual Article + Exam MCQ + One-Liner directly into Pending Review (never auto-published).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = aiTopicInput,
                            onValueChange = { aiTopicInput = it },
                            label = { Text("Paste PIB/RBI news summary or exam topic") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = aiSourceName,
                                onValueChange = { aiSourceName = it },
                                label = { Text("Source Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = aiSourceUrl,
                                onValueChange = { aiSourceUrl = it },
                                label = { Text("Source URL") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = { onGenerateAiDraft(aiTopicInput, aiSourceName, aiSourceUrl) },
                            enabled = uiState.aiAdminState !is AiTaskState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.aiAdminState is AiTaskState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating Bilingual Draft...")
                            } else {
                                Text("Generate Pending Draft with Gemini")
                            }
                        }
                        when (val st = uiState.aiAdminState) {
                            is AiTaskState.Success -> Text(st.message, style = MaterialTheme.typography.bodySmall, color = SfSuccessGreen)
                            is AiTaskState.Error -> Text(st.message, style = MaterialTheme.typography.bodySmall, color = SfErrorRed)
                            else -> Unit
                        }
                    }
                }
            }

            // Admin Feed URL Management Card
            item(key = "admin_feed_url_card") {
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
                                "Feed Source URL (Admin)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            TextButton(
                                onClick = {
                                    adminFeedUrlInput = UserPreferences.DEFAULT_FEED_URL
                                    onUpdateFeedUrl(UserPreferences.DEFAULT_FEED_URL)
                                },
                                modifier = Modifier.testTag("admin_reset_feed_url_button")
                            ) {
                                Text("Reset Default")
                            }
                        }
                        OutlinedTextField(
                            value = adminFeedUrlInput,
                            onValueChange = { adminFeedUrlInput = it },
                            label = { Text("JSON Feed or Base Repo URL (HTTPS)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_feed_url_input")
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onUpdateFeedUrl(adminFeedUrlInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_save_feed_url_button")
                            ) {
                                Text("Save Feed URL")
                            }
                            Button(
                                onClick = {
                                    onUpdateFeedUrl(adminFeedUrlInput)
                                    onSyncNow()
                                },
                                enabled = !uiState.isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_sync_feed_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                            ) {
                                Text(if (uiState.isSyncing) "Syncing..." else "Save & Sync")
                            }
                        }
                    }
                }
            }

            if (uiState.lastQualityReport != null) {
                item(key = "quality_report") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SfRoyalPurple)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Gemini Quality Audit", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SfRoyalPurple)
                                TextButton(onClick = onClearQualityReport) { Text("Dismiss") }
                            }
                            Text(uiState.lastQualityReport, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (uiState.totalPendingCount == 0) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SfSuccessGreen, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Review queue is clear!", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            } else {
                items(uiState.pendingArticles, key = { "pending_art_${it.id}" }) { article ->
                    PendingArticleEditorCard(
                        article = article,
                        onQualityAudit = { onRunAiQualityAudit(article) },
                        onApprove = onApproveArticle,
                        onReject = { onRejectArticle(article.id) }
                    )
                }
                items(uiState.pendingMcqs, key = { "pending_mcq_${it.id}" }) { mcq ->
                    PendingMcqEditorCard(
                        mcq = mcq,
                        onApprove = onApproveMcq,
                        onReject = { onRejectMcq(mcq.id) }
                    )
                }
                items(uiState.pendingOneLiners, key = { "pending_ol_${it.id}" }) { ol ->
                    PendingOneLinerEditorCard(
                        item = ol,
                        onApprove = onApproveOneLiner,
                        onReject = { onRejectOneLiner(ol.id) }
                    )
                }
            }
        }
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onDismiss = { showChangePinDialog = false },
            onSavePin = { newPin ->
                onUpdatePin(newPin)
                showChangePinDialog = false
            }
        )
    }
}

@Composable
private fun PendingArticleEditorCard(
    article: ArticleEntity,
    onQualityAudit: () -> Unit,
    onApprove: (ArticleEntity) -> Unit,
    onReject: () -> Unit
) {
    var editing by remember(article.id) { mutableStateOf(false) }
    var titleEn by remember(article.id) { mutableStateOf(article.titleEn) }
    var titleHi by remember(article.id) { mutableStateOf(article.titleHi) }
    var summaryEn by remember(article.id) { mutableStateOf(article.summaryPointsEn) }
    var summaryHi by remember(article.id) { mutableStateOf(article.summaryPointsHi) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = SfAmberContainer) {
                    Text(
                        text = if (article.isAiGenerated) "AI DRAFT • NEEDS REVIEW" else "PENDING NEWS",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E)
                    )
                }
                Row {
                    IconButton(onClick = onQualityAudit) {
                        Icon(Icons.Filled.FactCheck, contentDescription = "AI Quality Check", tint = SfRoyalPurple)
                    }
                    IconButton(onClick = { editing = !editing }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = SfRoyalPurple)
                    }
                }
            }

            if (editing) {
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (HI)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summaryEn, onValueChange = { summaryEn = it }, label = { Text("Summary (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summaryHi, onValueChange = { summaryHi = it }, label = { Text("Summary (HI)") }, modifier = Modifier.fillMaxWidth())
            } else {
                Text(titleEn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(titleHi, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(summaryEn, style = MaterialTheme.typography.bodySmall)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SfErrorRed)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reject")
                }
                Button(
                    onClick = {
                        onApprove(
                            article.copy(
                                titleEn = titleEn.trim(),
                                titleHi = titleHi.trim(),
                                summaryPointsEn = summaryEn.trim(),
                                summaryPointsHi = summaryHi.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1.4f),
                    colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                ) { Text("APPROVE & PUBLISH") }
            }
        }
    }
}

@Composable
private fun PendingMcqEditorCard(
    mcq: McqEntity,
    onApprove: (McqEntity) -> Unit,
    onReject: () -> Unit
) {
    var editing by remember(mcq.id) { mutableStateOf(false) }
    var questionEn by remember(mcq.id) { mutableStateOf(mcq.questionEn) }
    var questionHi by remember(mcq.id) { mutableStateOf(mcq.questionHi) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(8.dp), color = SfAmberContainer) {
                    Text(
                        "PENDING MCQ • ${mcq.category}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E)
                    )
                }
                IconButton(onClick = { editing = !editing }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit MCQ", tint = SfRoyalPurple)
                }
            }
            if (editing) {
                OutlinedTextField(value = questionEn, onValueChange = { questionEn = it }, label = { Text("Question (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = questionHi, onValueChange = { questionHi = it }, label = { Text("Question (HI)") }, modifier = Modifier.fillMaxWidth())
            } else {
                Text(questionEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(questionHi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = SfErrorRed)) {
                    Text("Reject")
                }
                Button(
                    onClick = { onApprove(mcq.copy(questionEn = questionEn.trim(), questionHi = questionHi.trim())) },
                    modifier = Modifier.weight(1.4f),
                    colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                ) { Text("APPROVE & PUBLISH") }
            }
        }
    }
}

@Composable
private fun PendingOneLinerEditorCard(
    item: OneLinerEntity,
    onApprove: (OneLinerEntity) -> Unit,
    onReject: () -> Unit
) {
    var editing by remember(item.id) { mutableStateOf(false) }
    var textEn by remember(item.id) { mutableStateOf(item.textEn) }
    var textHi by remember(item.id) { mutableStateOf(item.textHi) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(8.dp), color = SfAmberContainer) {
                    Text(
                        "PENDING ONE-LINER",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF92400E)
                    )
                }
                IconButton(onClick = { editing = !editing }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit One-Liner", tint = SfRoyalPurple)
                }
            }
            if (editing) {
                OutlinedTextField(value = textEn, onValueChange = { textEn = it }, label = { Text("Text (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = textHi, onValueChange = { textHi = it }, label = { Text("Text (HI)") }, modifier = Modifier.fillMaxWidth())
            } else {
                Text(textEn, style = MaterialTheme.typography.bodyMedium)
                Text(textHi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = SfErrorRed)) {
                    Text("Reject")
                }
                Button(
                    onClick = { onApprove(item.copy(textEn = textEn.trim(), textHi = textHi.trim())) },
                    modifier = Modifier.weight(1.4f),
                    colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
                ) { Text("APPROVE & PUBLISH") }
            }
        }
    }
}

@Composable
private fun AdminPinDialog(
    onDismiss: () -> Unit,
    onSubmitPin: (String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SfRoyalPurple) },
        title = { Text("Enter 4-Digit Admin PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Default PIN is 1234.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { input ->
                        if (input.length <= 4 && input.all { it.isDigit() }) {
                            pin = input
                            isError = false
                        }
                    },
                    label = { Text("4-Digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Incorrect PIN", color = SfErrorRed) }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ok = onSubmitPin(pin)
                    if (!ok) isError = true
                },
                enabled = pin.length == 4,
                colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple),
                modifier = Modifier.testTag("admin_pin_unlock_button")
            ) { Text("Unlock") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ChangePinDialog(
    onDismiss: () -> Unit,
    onSavePin: (String) -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Admin PIN") },
        text = {
            OutlinedTextField(
                value = newPin,
                onValueChange = { input -> if (input.length <= 4 && input.all { it.isDigit() }) newPin = input },
                label = { Text("New 4-Digit PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSavePin(newPin) },
                enabled = newPin.length == 4,
                colors = ButtonDefaults.buttonColors(containerColor = SfRoyalPurple)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private const val SAMPLE_AUTOMATION_JSON = """{
  "generated_at": "2026-12-16T06:00:00Z",
  "articles": [
    {
      "id": "gh_art_201",
      "date": "2026-12-16",
      "category": "SCHEMES",
      "title_en": "PM Surya Ghar Muft Bijli Yojana Crosses 10 Lakh Rooftop Installations",
      "title_hi": "पीएम सूर्य घर मुफ्त बिजली योजना ने 10 लाख रूफटॉप स्थापना का आंकड़ा पार किया",
      "summary_points_en": ["Provides up to 300 units free electricity per month.", "Central subsidy up to ₹78,000 for 3 kW systems."],
      "summary_points_hi": ["प्रति माह 300 यूनिट तक मुफ्त बिजली प्रदान करता है।", "3 kW प्रणाली के लिए ₹78,000 तक केंद्रीय सब्सिडी।"],
      "source_name": "PIB India",
      "source_url": "https://pib.gov.in/"
    }
  ],
  "mcqs": [],
  "one_liners": []
}"""
