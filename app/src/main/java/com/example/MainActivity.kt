package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.LumaTab
import com.example.ui.LumaViewModel
import com.example.ui.components.FloatingGlassBottomDock
import com.example.ui.components.ObsidianVioletBackdrop
import com.example.ui.screens.FullScreenCardEditor
import com.example.ui.screens.MoveToScheduleDialog
import com.example.ui.screens.NamePromptDialog
import com.example.ui.screens.OverallNotesScreen
import com.example.ui.screens.PengingatScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SetelanScreen
import com.example.ui.theme.LumaNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LumaNoteTheme {
                LumaNoteApp()
            }
        }
    }
}

@Composable
fun LumaNoteApp(
    viewModel: LumaViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LumaStrings.forLanguage(state.settings.language)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Scheduled alarms will post notifications whenever permission is granted */ }
    )

    val shouldShowNameDialog =
        (state.settingsLoaded && !state.settings.hasPromptedName) || state.showNameEditDialog

    LaunchedEffect(
        state.settingsLoaded,
        state.settings.hasRequestedNotifPermission
    ) {
        if (
            state.settingsLoaded &&
            !state.settings.hasRequestedNotifPermission &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            viewModel.markNotifPermissionRequested()
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    BackHandler(enabled = state.activeTab != LumaTab.OVERALL && state.editingCard == null) {
        viewModel.selectTab(LumaTab.OVERALL)
    }

    if (shouldShowNameDialog) {
        NamePromptDialog(
            initialName = state.settings.userName,
            strings = strings,
            onDismiss = viewModel::dismissNamePrompt,
            onSaveName = viewModel::saveUserName
        )
    }

    val isEditorVisible = state.editingCard != null
    var lastEditingCard by remember { mutableStateOf<ScheduleEntity?>(null) }
    if (state.editingCard != null) {
        lastEditingCard = state.editingCard
    }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (isEditorVisible) 0.56f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "editorScrimAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        val mainContentModifier = if (isEditorVisible && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier
                .fillMaxSize()
                .blur(12.dp)
        } else {
            Modifier.fillMaxSize()
        }

        Box(modifier = mainContentModifier) {
            ObsidianVioletBackdrop(activeTab = state.activeTab)

            // Directional Spatial Slide + Micro-Scale Tab Transition
            AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val enterTransition = slideInHorizontally(
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth ->
                            val offset = (fullWidth * 0.14f).toInt()
                            if (forward) offset else -offset
                        }
                    ) + scaleIn(
                        initialScale = 0.98f,
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(durationMillis = 220))

                    val exitTransition = slideOutHorizontally(
                        animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth ->
                            val offset = (fullWidth * 0.10f).toInt()
                            if (forward) -offset else offset
                        }
                    ) + scaleOut(
                        targetScale = 0.98f,
                        animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(durationMillis = 170))

                    enterTransition togetherWith exitTransition
                },
                label = "spatialTabSlide",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    LumaTab.OVERALL -> OverallNotesScreen(
                        state = state,
                        strings = strings,
                        onOpenReminder = { viewModel.selectTab(LumaTab.PENGINGAT) },
                        onSearchQueryChanged = viewModel::setOverallSearchQuery,
                        onSelectFilterType = viewModel::setOverallFilterType,
                        onSelectColorFilter = viewModel::setOverallColorFilter,
                        onCreateNewNote = viewModel::startNewOverallNote,
                        onOpenCardForEdit = viewModel::openCardForEdit,
                        onRequestMoveToSchedule = viewModel::requestMoveToSchedule,
                        onMoveToOverallNotes = viewModel::moveToOverallNotes,
                        onEnterSelectionMode = viewModel::enterSelectionMode,
                        onToggleCardSelection = viewModel::toggleCardSelection,
                        onClearSelection = viewModel::clearSelectionMode,
                        onPinSelected = viewModel::pinSelectedCards,
                        onDeleteSelected = viewModel::deleteSelectedCards,
                        onOpenBatchShare = viewModel::openBatchShareFormatDialog,
                        onDismissBatchShare = viewModel::dismissBatchShareFormatDialog,
                        onShareSelectedFormat = viewModel::shareSelectedCards,
                        onCopySelected = viewModel::copySelectedCardsToClipboard,
                        onReorderCards = viewModel::reorderCards,
                        onToggleLineDone = viewModel::toggleLineDone,
                        onTogglePriority = viewModel::togglePriority
                    )

                    LumaTab.SCHEDULE -> ScheduleScreen(
                        state = state,
                        strings = strings,
                        onSelectDate = viewModel::selectDate,
                        onPrevMonth = viewModel::previousMonth,
                        onNextMonth = viewModel::nextMonth,
                        onSelectFilter = viewModel::setFilter,
                        onCreateNewSchedule = viewModel::startNewScheduleForSelectedDate,
                        onOpenCardForEdit = viewModel::openCardForEdit,
                        onEnterSelectionMode = viewModel::enterSelectionMode,
                        onToggleCardSelection = viewModel::toggleCardSelection,
                        onClearSelection = viewModel::clearSelectionMode,
                        onPinSelected = viewModel::pinSelectedCards,
                        onDeleteSelected = viewModel::deleteSelectedCards,
                        onOpenBatchShare = viewModel::openBatchShareFormatDialog,
                        onDismissBatchShare = viewModel::dismissBatchShareFormatDialog,
                        onShareSelectedFormat = viewModel::shareSelectedCards,
                        onCopySelected = viewModel::copySelectedCardsToClipboard,
                        onReorderCards = viewModel::reorderCards,
                        onToggleLineDone = viewModel::toggleLineDone,
                        onTogglePriority = viewModel::togglePriority,
                        onMoveToOverallNotes = viewModel::moveToOverallNotes,
                        onShareFormat = viewModel::shareSchedules,
                        onRequestClearAll = viewModel::requestClearAllForSelectedDate,
                        onDismissClearAll = viewModel::dismissClearAllDialog,
                        onConfirmClearAll = viewModel::confirmClearAllForSelectedDate
                    )

                    LumaTab.PENGINGAT -> PengingatScreen(
                        state = state,
                        strings = strings,
                        onBackToNotes = { viewModel.selectTab(LumaTab.OVERALL) },
                        onToggleNightReminder = viewModel::toggleNightReminder,
                        onSelectNightTime = viewModel::setNightReminderTime,
                        onSetNightCustomText = viewModel::setNightReminderCustomText,
                        onToggleTimeFormat = viewModel::setUse24HourFormat,
                        onToggleDayOfReminder = viewModel::toggleDayOfReminder,
                        onSelectLeadMinutes = viewModel::setDayOfLeadMinutes
                    )

                    LumaTab.SETELAN -> SetelanScreen(
                        state = state,
                        strings = strings,
                        onEditName = viewModel::openNameEditDialog,
                        onSelectLanguage = viewModel::setLanguage,
                        onOpenReminder = { viewModel.selectTab(LumaTab.PENGINGAT) },
                        onToggleCalendarSync = viewModel::toggleCalendarSync,
                        onToggleSoundHaptics = viewModel::toggleSoundHaptics,
                        onSelectExportFormat = viewModel::setDefaultExportFormat,
                        onSelectTimeFormat = viewModel::setUse24HourFormat
                    )
                }
            }

            FloatingGlassBottomDock(
                activeTab = state.activeTab,
                strings = strings,
                hapticsEnabled = state.settings.soundHapticsEnabled,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        if (scrimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = scrimAlpha))
            )
        }

        // Container-Morph / Shared-Axis Zoom Overlay for Full-Screen Note Creation & Edit
        AnimatedVisibility(
            visible = isEditorVisible,
            enter = scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f)
            ) + fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)),
            exit = scaleOut(
                targetScale = 0.94f,
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 200))
        ) {
            lastEditingCard?.let { card ->
                FullScreenCardEditor(
                    card = card,
                    language = state.settings.language,
                    use24HourFormat = state.settings.use24HourFormat,
                    soundHapticsEnabled = state.settings.soundHapticsEnabled,
                    strings = strings,
                    onToggleTimeFormat = viewModel::setUse24HourFormat,
                    onDismiss = viewModel::dismissEditCard,
                    onDelete = { viewModel.deleteCard(card.id) },
                    onMoveCardAction = {
                        if (card.isOverallNote()) {
                            viewModel.requestMoveToSchedule(card)
                        } else {
                            viewModel.moveToOverallNotes(card)
                        }
                    },
                    onSave = { mode, time, title, lines, priority, done, pinned, checklist, cardColor, linkUrl, linkTitle, linkDomain ->
                        viewModel.saveEditedCard(
                            original = card,
                            mode = mode,
                            timeText = time,
                            title = title,
                            lines = lines,
                            isPriority = priority,
                            isDone = done,
                            isPinned = pinned,
                            isChecklist = checklist,
                            cardColor = cardColor,
                            linkUrl = linkUrl,
                            linkTitle = linkTitle,
                            linkDomain = linkDomain
                        )
                    }
                )
            }
        }

        state.movingCardToSchedule?.let { movingCard ->
            MoveToScheduleDialog(
                card = movingCard,
                initialDate = state.selectedDate,
                initialTime = movingCard.timeText.ifBlank { "09:00" },
                use24HourFormat = state.settings.use24HourFormat,
                language = state.settings.language,
                strings = strings,
                onToggleTimeFormat = viewModel::setUse24HourFormat,
                onDismiss = viewModel::dismissMoveToSchedule,
                onConfirm = viewModel::confirmMoveToSchedule
            )
        }
    }
}
