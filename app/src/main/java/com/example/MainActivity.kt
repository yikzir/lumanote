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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LumaStrings
import com.example.ui.LumaTab
import com.example.ui.LumaViewModel
import com.example.ui.components.CompletionSoundPlayer
import com.example.ui.components.FloatingGlassBottomDock
import com.example.ui.components.ObsidianVioletBackdrop
import com.example.ui.screens.CatatanScreen
import com.example.ui.screens.FullScreenCardEditor
import com.example.ui.screens.KalenderScreen
import com.example.ui.screens.MoveToScheduleDialog
import com.example.ui.screens.NamePromptDialog
import com.example.ui.screens.OverallNotesScreen
import com.example.ui.screens.PengingatScreen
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

    LaunchedEffect(state.completionChimePulse) {
        if (state.completionChimePulse > 0) {
            CompletionSoundPlayer.playSoftChime(state.settings.soundHapticsEnabled)
            viewModel.consumeCompletionChime()
        }
    }

    BackHandler(enabled = state.activeTab != LumaTab.CATATAN && state.editingCard == null) {
        viewModel.selectTab(LumaTab.CATATAN)
    }

    if (shouldShowNameDialog) {
        NamePromptDialog(
            initialName = state.settings.userName,
            strings = strings,
            onDismiss = viewModel::dismissNamePrompt,
            onSaveName = viewModel::saveUserName
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ObsidianVioletBackdrop()

        Crossfade(
            targetState = state.activeTab,
            animationSpec = tween(durationMillis = 180),
            label = "tabCrossfade",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            when (tab) {
                LumaTab.CATATAN -> CatatanScreen(
                    state = state,
                    strings = strings,
                    onOpenCalendar = { viewModel.selectTab(LumaTab.KALENDER) },
                    onOpenReminder = { viewModel.selectTab(LumaTab.PENGINGAT) },
                    onSelectFilter = viewModel::setFilter,
                    onExpandComposer = viewModel::expandComposer,
                    onSelectComposerMode = viewModel::setComposerMode,
                    onSelectComposerTime = viewModel::setComposerTime,
                    onToggleTimeFormat = viewModel::setUse24HourFormat,
                    onComposerTitleChanged = viewModel::updateComposerTitle,
                    onComposerPointsChanged = viewModel::updateComposerPointsText,
                    onToggleComposerPriority = viewModel::toggleComposerPriority,
                    onCommitCard = viewModel::commitComposerCard,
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
                    onToggleDone = viewModel::toggleDone,
                    onDismissMarkDone = viewModel::dismissMarkDoneConfirmation,
                    onConfirmMarkDone = viewModel::confirmMarkDoneConfirmation,
                    onToggleLineDone = viewModel::toggleLineDone,
                    onTogglePriority = viewModel::togglePriority,
                    onMoveToOverallNotes = viewModel::moveToOverallNotes,
                    onShareFormat = viewModel::shareSchedules,
                    onRequestClearAll = viewModel::requestClearAllForSelectedDate,
                    onDismissClearAll = viewModel::dismissClearAllDialog,
                    onConfirmClearAll = viewModel::confirmClearAllForSelectedDate
                )

                LumaTab.OVERALL -> OverallNotesScreen(
                    state = state,
                    strings = strings,
                    onSearchQueryChanged = viewModel::setOverallSearchQuery,
                    onSelectFilterType = viewModel::setOverallFilterType,
                    onSelectColorFilter = viewModel::setOverallColorFilter,
                    onExpandComposer = viewModel::expandOverallComposer,
                    onComposerTitleChanged = viewModel::updateOverallComposerTitle,
                    onComposerPointsChanged = viewModel::updateOverallComposerPoints,
                    onToggleComposerPriority = viewModel::toggleOverallComposerPriority,
                    onCommitOverallNote = viewModel::commitOverallComposerCard,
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
                    onToggleDone = viewModel::toggleDone,
                    onDismissMarkDone = viewModel::dismissMarkDoneConfirmation,
                    onConfirmMarkDone = viewModel::confirmMarkDoneConfirmation,
                    onToggleLineDone = viewModel::toggleLineDone,
                    onTogglePriority = viewModel::togglePriority
                )

                LumaTab.KALENDER -> KalenderScreen(
                    state = state,
                    strings = strings,
                    onSelectDate = viewModel::selectDate,
                    onPrevMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onOpenNotes = viewModel::openNotesForSelectedDate
                )

                LumaTab.PENGINGAT -> PengingatScreen(
                    state = state,
                    strings = strings,
                    onBackToNotes = { viewModel.selectTab(LumaTab.CATATAN) },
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

        // Full-Screen Card Edit Mode Overlay
        AnimatedVisibility(
            visible = state.editingCard != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            state.editingCard?.let { card ->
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
