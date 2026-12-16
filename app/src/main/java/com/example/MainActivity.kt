package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.MainTab
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.ProfileDestination
import com.example.ui.components.SfTopHeader
import com.example.ui.screens.CurrentAffairsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ProfileAndAdminScreen
import com.example.ui.screens.QuizScorecardScreen
import com.example.ui.screens.StudentLoginScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.theme.SfCurrentAffairsTheme
import com.example.ui.theme.SfLavenderStart
import com.example.ui.theme.SfRoyalPurple
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }

            SfCurrentAffairsTheme(
                darkTheme = uiState.preferences.darkModeEnabled,
                fontScale = uiState.preferences.fontScalePreset.multiplier
            ) {
                when {
                    !uiState.isAuthLoaded -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = SfRoyalPurple)
                        }
                    }
                    !uiState.preferences.isLoggedIn -> {
                        StudentLoginScreen(
                            onLoginSuccess = viewModel::loginStudent
                        )
                    }
                    else -> {
                        SfCurrentAffairsAppScreen(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SfCurrentAffairsAppScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val activeScorecard = uiState.activeScorecard
    if (activeScorecard != null) {
        QuizScorecardScreen(
            scorecard = activeScorecard,
            studentName = uiState.preferences.userName,
            languageMode = uiState.languageMode,
            onClose = viewModel::closeScorecard
        )
        return
    }

    if (uiState.selectedTab != MainTab.HOME &&
        uiState.openedArticleId == null &&
        uiState.activeMockSession == null &&
        !(uiState.selectedTab == MainTab.PROFILE && uiState.profileDestination != ProfileDestination.MENU)
    ) {
        BackHandler {
            viewModel.selectTab(MainTab.HOME)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SfTopHeader(
                languageMode = uiState.languageMode,
                isOnline = uiState.isOnline,
                isSyncing = uiState.isSyncing,
                onSelectLanguage = viewModel::setLanguageMode,
                onSyncClick = viewModel::syncLatest
            )
        },
        bottomBar = {
            SfBottomNavigationBar(
                uiState = uiState,
                onSelectTab = viewModel::selectTab
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                when (uiState.selectedTab) {
                    MainTab.HOME -> {
                        HomeDashboardScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onSyncLatest = viewModel::syncLatest,
                            onOpenArticle = { id ->
                                viewModel.selectTab(MainTab.CURRENT_AFFAIRS)
                                viewModel.openArticleDetail(id)
                            },
                            onNavigateTab = viewModel::selectTab,
                            onNavigateCategoryAffairs = { cat ->
                                viewModel.selectCategory(cat)
                                viewModel.selectTab(MainTab.CURRENT_AFFAIRS)
                            },
                            onOpenPracticeSub = { sub ->
                                viewModel.selectPracticeSubTab(sub)
                                viewModel.selectTab(MainTab.PRACTICE)
                            },
                            onOpenStudySub = { sub ->
                                viewModel.selectStudySubTab(sub)
                                viewModel.selectTab(MainTab.STUDY)
                            },
                            onOpenBookmarks = {
                                viewModel.selectTab(MainTab.PROFILE)
                                viewModel.navigateProfile(ProfileDestination.BOOKMARKS)
                            }
                        )
                    }

                    MainTab.CURRENT_AFFAIRS -> {
                        CurrentAffairsScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onSelectDate = viewModel::selectDate,
                            onSelectCategory = viewModel::selectCategory,
                            onOpenArticle = viewModel::openArticleDetail,
                            onToggleBookmark = viewModel::toggleArticleBookmark,
                            onPlayAudio = viewModel::playArticleAudio,
                            onSaveNote = viewModel::saveUserNote,
                            onAskAiTutor = viewModel::askAiExamTutor,
                            onSelectLinkedMcqAnswer = viewModel::submitMcqAnswer,
                            onToggleMcqBookmark = viewModel::toggleMcqBookmark,
                            onStepFontDown = viewModel::stepFontSizeDown,
                            onStepFontUp = viewModel::stepFontSizeUp,
                            onShowMessage = viewModel::showMessage
                        )
                    }

                    MainTab.PRACTICE -> {
                        PracticeHubScreen(
                            uiState = uiState,
                            onSelectSubTab = viewModel::selectPracticeSubTab,
                            onSelectFilterMode = viewModel::selectPracticeFilter,
                            onSelectMcqAnswer = viewModel::submitMcqAnswer,
                            onResetMcqProgress = viewModel::resetMcqProgress,
                            onSubmitDailyQuiz = viewModel::submitDailyQuiz,
                            onToggleMcqBookmark = viewModel::toggleMcqBookmark,
                            onStartMockTest = viewModel::startMockTest,
                            onSelectMockOption = viewModel::selectMockOption,
                            onClearMockOption = viewModel::clearMockOption,
                            onToggleMarkForReview = viewModel::toggleMarkForReview,
                            onJumpMockQuestion = viewModel::jumpToMockQuestion,
                            onTickMockTimer = viewModel::tickMockTimer,
                            onSubmitMockTest = viewModel::submitActiveMockTest,
                            onDismissMockResult = viewModel::dismissMockResult,
                            onDeleteNote = viewModel::deleteUserNote
                        )
                    }

                    MainTab.STUDY -> {
                        StudyHubScreen(
                            uiState = uiState,
                            onSelectSubTab = viewModel::selectStudySubTab,
                            onToggleShowHindiOneLiners = viewModel::toggleShowHindiOneLiners,
                            onToggleOneLinerBookmark = viewModel::toggleOneLinerBookmark,
                            onToggleBiharBookmark = viewModel::toggleBiharNoteBookmark,
                            onOpenArticle = { id ->
                                viewModel.selectTab(MainTab.CURRENT_AFFAIRS)
                                viewModel.openArticleDetail(id)
                            },
                            onDownloadMagazinePdf = viewModel::downloadMagazinePdf,
                            onPlayAudio = viewModel::playArticleAudio,
                            onDownloadAudio = viewModel::downloadArticleAudio,
                            onStopAudio = viewModel::stopAudio,
                            onSetAudioSpeed = viewModel::setAudioSpeed,
                            onShowMessage = viewModel::showMessage
                        )
                    }

                    MainTab.PROFILE -> {
                        ProfileAndAdminScreen(
                            uiState = uiState,
                            onNavigate = viewModel::navigateProfile,
                            onSelectExam = viewModel::setTargetExam,
                            onSelectFontScale = viewModel::setFontScalePreset,
                            onLogout = viewModel::logoutStudent,
                            onToggleDarkMode = viewModel::setDarkMode,
                            onToggleBackgroundSync = viewModel::setBackgroundSync,
                            onUpdateNotificationPref = viewModel::updateNotificationPref,
                            onTogglePremium = viewModel::setPremiumUnlocked,
                            onUpdateFeedUrl = viewModel::updateFeedUrl,
                            onSyncNow = viewModel::syncLatest,
                            onImportJson = viewModel::importJsonFeed,
                            onToggleArticleBookmark = viewModel::toggleArticleBookmark,
                            onToggleMcqBookmark = viewModel::toggleMcqBookmark,
                            onToggleOneLinerBookmark = viewModel::toggleOneLinerBookmark,
                            onVerifyPin = viewModel::verifyAdminPin,
                            onLockAdmin = viewModel::lockAdminPanel,
                            onUpdatePin = viewModel::updateAdminPin,
                            onGenerateAiDraft = viewModel::generateAiPendingDraft,
                            onRunAiQualityAudit = viewModel::runAiQualityAudit,
                            onClearQualityReport = viewModel::clearQualityReport,
                            onApproveArticle = viewModel::approveArticle,
                            onRejectArticle = viewModel::rejectArticle,
                            onApproveMcq = viewModel::approveMcq,
                            onRejectMcq = viewModel::rejectMcq,
                            onApproveOneLiner = viewModel::approveOneLiner,
                            onRejectOneLiner = viewModel::rejectOneLiner
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SfBottomNavigationBar(
    uiState: MainUiState,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        val items = listOf(
            Triple(MainTab.HOME, MainTab.HOME.label, Icons.Filled.Home to Icons.Outlined.Home),
            Triple(MainTab.CURRENT_AFFAIRS, MainTab.CURRENT_AFFAIRS.label, Icons.Filled.Newspaper to Icons.Outlined.Newspaper),
            Triple(MainTab.PRACTICE, MainTab.PRACTICE.label, Icons.Filled.Quiz to Icons.Outlined.Quiz),
            Triple(MainTab.STUDY, MainTab.STUDY.label, Icons.Filled.MenuBook to Icons.Outlined.MenuBook),
            Triple(MainTab.PROFILE, MainTab.PROFILE.label, Icons.Filled.Person to Icons.Outlined.Person)
        )

        items.forEach { (tab, label, icons) ->
            val selected = uiState.selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    val iconVector = if (selected) icons.first else icons.second
                    if (tab == MainTab.PROFILE && uiState.totalPendingCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = SfRoyalPurple) {
                                    Text(uiState.totalPendingCount.toString())
                                }
                            }
                        ) {
                            Icon(imageVector = iconVector, contentDescription = label)
                        }
                    } else {
                        Icon(imageVector = iconVector, contentDescription = label)
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SfRoyalPurple,
                    selectedTextColor = SfRoyalPurple,
                    indicatorColor = SfLavenderStart,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
