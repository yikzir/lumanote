package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.EntryType
import com.example.data.ExportFormat
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.LumaUiState
import com.example.ui.ScheduleFilter
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderPill
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import java.util.Calendar

@Composable
fun CatatanScreen(
    state: LumaUiState,
    strings: LumaStrings,
    onOpenCalendar: () -> Unit,
    onOpenReminder: () -> Unit,
    onSelectFilter: (ScheduleFilter) -> Unit,
    onExpandComposer: (Boolean) -> Unit,
    onSelectComposerMode: (EntryType) -> Unit,
    onSelectComposerTime: (String) -> Unit,
    onToggleTimeFormat: (Boolean) -> Unit,
    onComposerTitleChanged: (String) -> Unit,
    onComposerPointsChanged: (String) -> Unit,
    onToggleComposerPriority: () -> Unit,
    onCommitCard: () -> Unit,
    onOpenCardForEdit: (ScheduleEntity) -> Unit,
    onEnterSelectionMode: (Long) -> Unit,
    onToggleCardSelection: (Long) -> Unit,
    onClearSelection: () -> Unit,
    onPinSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onOpenBatchShare: () -> Unit,
    onDismissBatchShare: () -> Unit,
    onShareSelectedFormat: (ExportFormat) -> Unit,
    onCopySelected: () -> Unit,
    onReorderCards: (List<ScheduleEntity>) -> Unit,
    onToggleDone: (ScheduleEntity) -> Unit,
    onDismissMarkDone: () -> Unit,
    onConfirmMarkDone: (Boolean) -> Unit,
    onToggleLineDone: (ScheduleEntity, Int) -> Unit,
    onTogglePriority: (ScheduleEntity) -> Unit,
    onMoveToOverallNotes: (ScheduleEntity) -> Unit,
    onShareFormat: (ExportFormat) -> Unit,
    onRequestClearAll: () -> Unit,
    onDismissClearAll: () -> Unit,
    onConfirmClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = state.settings.soundHapticsEnabled
    var overflowExpanded by remember { mutableStateOf(false) }
    var showComposerTimePicker by remember { mutableStateOf(false) }
    var horizontalSwipeDistance by remember { mutableFloatStateOf(0f) }

    val isSelectionMode = state.selectedCardIds.isNotEmpty()
    BackHandler(enabled = isSelectionMode) {
        onClearSelection()
    }

    val gridState = rememberLazyGridState()
    var orderedCards by remember { mutableStateOf(state.filteredSchedules) }
    var draggingCardId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var isDraggingMoved by remember { mutableStateOf(false) }
    var totalDragDistance by remember { mutableFloatStateOf(0f) }
    var swapLocked by remember { mutableStateOf(false) }

    LaunchedEffect(state.filteredSchedules) {
        if (draggingCardId == null) {
            orderedCards = state.filteredSchedules
        }
    }

    LaunchedEffect(orderedCards) {
        if (swapLocked) {
            withFrameNanos { }
            swapLocked = false
        }
    }

    val currentHour = remember(state.activeTab, state.settings.userName, state.settings.language) {
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    if (showComposerTimePicker) {
        GlassTimePickerDialog(
            initialTime = state.composer.timeText,
            use24HourFormat = state.settings.use24HourFormat,
            strings = strings,
            onToggleTimeFormat = onToggleTimeFormat,
            onDismiss = { showComposerTimePicker = false },
            onTimeSelected = { chosen ->
                onSelectComposerTime(chosen)
                showComposerTimePicker = false
            }
        )
    }

    if (state.showBatchShareFormatDialog && isSelectionMode) {
        BatchShareFormatDialog(
            selectedCount = state.selectedCardIds.size,
            defaultFormat = state.settings.defaultExportFormat,
            strings = strings,
            onDismiss = onDismissBatchShare,
            onExportFormat = onShareSelectedFormat,
            onCopyToClipboard = onCopySelected
        )
    }

    if (state.showClearConfirmDialog) {
        ClearAllConfirmDialog(
            dateLabel = strings.formatShortDate(state.selectedDate, state.settings.language),
            strings = strings,
            onDismiss = onDismissClearAll,
            onConfirm = onConfirmClearAll
        )
    }

    state.pendingCompletionCard?.let { pendingCard ->
        val uncheckedCount = pendingCard.parsedBodyLines().count { it.isChecklist && !it.isDone }
        MarkCardDoneConfirmDialog(
            uncheckedCount = uncheckedCount,
            language = state.settings.language,
            strings = strings,
            onDismiss = onDismissMarkDone,
            onConfirmKeepAsIs = { onConfirmMarkDone(false) },
            onConfirmCheckAll = { onConfirmMarkDone(true) }
        )
    }

    val selectedEntities = state.selectedDateSchedules.filter { it.id in state.selectedCardIds }
    val allSelectedPinned = selectedEntities.isNotEmpty() && selectedEntities.all { it.isPinned }

    val pinnedCards = orderedCards.filter { it.isPinned }
    val unpinnedCards = orderedCards.filter { !it.isPinned }

    fun handleLongDragStart(cardId: Long) {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        draggingCardId = cardId
        dragOffset = Offset.Zero
        isDraggingMoved = false
        totalDragDistance = 0f
        swapLocked = false
    }

    fun handleLongDragMove(cardId: Long, dragAmount: Offset) {
        if (draggingCardId != cardId) return
        totalDragDistance += dragAmount.getDistance()
        if (!isDraggingMoved && totalDragDistance > 16f) {
            isDraggingMoved = true
        }
        if (!isDraggingMoved) return

        dragOffset += dragAmount
        if (swapLocked) return

        val visibleItems = gridState.layoutInfo.visibleItemsInfo
        val draggedInfo = visibleItems.firstOrNull { it.key == cardId } ?: return
        val draggedEntity = orderedCards.firstOrNull { it.id == cardId } ?: return

        val centerX = draggedInfo.offset.x + draggedInfo.size.width / 2f + dragOffset.x
        val centerY = draggedInfo.offset.y + draggedInfo.size.height / 2f + dragOffset.y

        val targetInfo = visibleItems.firstOrNull { info ->
            val targetId = info.key as? Long ?: return@firstOrNull false
            if (targetId == cardId) return@firstOrNull false
            val targetEntity = orderedCards.firstOrNull { it.id == targetId } ?: return@firstOrNull false
            if (targetEntity.isPinned != draggedEntity.isPinned) return@firstOrNull false

            centerX >= info.offset.x &&
                centerX <= info.offset.x + info.size.width &&
                centerY >= info.offset.y &&
                centerY <= info.offset.y + info.size.height
        } ?: return

        val targetId = targetInfo.key as? Long ?: return
        val fromIdx = orderedCards.indexOfFirst { it.id == cardId }
        val toIdx = orderedCards.indexOfFirst { it.id == targetId }
        if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
            swapLocked = true
            val mutable = orderedCards.toMutableList()
            val moved = mutable.removeAt(fromIdx)
            mutable.add(toIdx, moved)
            orderedCards = mutable

            dragOffset += Offset(
                (draggedInfo.offset.x - targetInfo.offset.x).toFloat(),
                (draggedInfo.offset.y - targetInfo.offset.y).toFloat()
            )
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun handleLongDragEnd(cardId: Long) {
        if (draggingCardId != cardId) return
        val wasDragged = isDraggingMoved
        val finalOrder = orderedCards
        draggingCardId = null
        dragOffset = Offset.Zero
        isDraggingMoved = false
        totalDragDistance = 0f
        swapLocked = false

        if (wasDragged) {
            onReorderCards(finalOrder)
        } else {
            if (isSelectionMode) {
                onToggleCardSelection(cardId)
            } else {
                onEnterSelectionMode(cardId)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isSelectionMode) {
                detectHorizontalDragGestures(
                    onDragStart = { horizontalSwipeDistance = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        if (draggingCardId == null && !isSelectionMode) {
                            horizontalSwipeDistance += dragAmount
                        }
                    },
                    onDragEnd = {
                        if (draggingCardId == null && !isSelectionMode && horizontalSwipeDistance > 140f) {
                            onOpenCalendar()
                        }
                        horizontalSwipeDistance = 0f
                    }
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("notes_grid_container"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Greeting Header (hidden seamlessly when ContextualSelectionTopBar overlays it)
            item(key = "header", span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isSelectionMode) 0f else 1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .testTag("header_date_link")
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isSelectionMode, onClick = onOpenCalendar)
                                .padding(vertical = 2.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.formatShortDate(state.selectedDate, state.settings.language),
                                style = MaterialTheme.typography.labelSmall,
                                color = VioletPrimary
                            )
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = stringResource(R.string.cd_calendar_month),
                                tint = VioletPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = strings.formatGreeting(
                                hourOfDay = currentHour,
                                userName = state.settings.userName,
                                lang = state.settings.language
                            ),
                            style = MaterialTheme.typography.displayLarge,
                            color = ObsidianOnSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("greeting_header_title")
                        )
                    }

                    Spacer(modifier = Modifier.size(8.dp))

                    GlassHeaderPill(
                        onClick = { if (!isSelectionMode) onOpenReminder() },
                        testTag = "header_night_pill",
                        contentDescriptionText = stringResource(R.string.cd_night_reminder)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = null,
                            tint = if (state.settings.nightReminderEnabled) VioletPrimary else ObsidianOnSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (state.settings.nightReminderEnabled) {
                                strings.formatTime(state.settings.nightReminderTime, state.settings.use24HourFormat)
                            } else {
                                strings.disabledLabel
                            },
                            style = LumaMonoTimeStyle,
                            color = if (state.settings.nightReminderEnabled) ObsidianOnSurface else ObsidianOnSurfaceVariant
                        )
                    }
                }
            }

            // Filter Chips + Priority Summary + 3-Dot Overflow Menu
            item(key = "filters", span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChipButton(
                            label = strings.filterAll,
                            selected = state.filter == ScheduleFilter.ALL,
                            leadingStar = false,
                            testTag = "filter_all_chip",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectFilter(ScheduleFilter.ALL)
                            }
                        )
                        FilterChipButton(
                            label = strings.filterPriority,
                            selected = state.filter == ScheduleFilter.PRIORITY,
                            leadingStar = true,
                            testTag = "filter_priority_chip",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectFilter(ScheduleFilter.PRIORITY)
                            }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.selectedDatePriorityCount} ${strings.priorityCountSuffix}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianOnSurfaceVariant,
                            modifier = Modifier.testTag("priority_summary_count")
                        )

                        Box {
                            Surface(
                                onClick = { overflowExpanded = true },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("share_menu_button"),
                                shape = CircleShape,
                                color = ObsidianSurfaceLow.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = stringResource(R.string.cd_share_menu),
                                        tint = ObsidianOnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = overflowExpanded,
                                onDismissRequest = { overflowExpanded = false },
                                containerColor = ObsidianSurface.copy(alpha = 0.96f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f))
                            ) {
                                Text(
                                    text = strings.shareAs,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianOnSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                                ShareFormatMenuItem(
                                    label = strings.shareTxtLabel,
                                    ext = ".txt",
                                    isDefault = state.settings.defaultExportFormat == ExportFormat.TXT,
                                    defaultBadge = strings.defaultBadge,
                                    testTag = "export_txt_item",
                                    onClick = {
                                        overflowExpanded = false
                                        onShareFormat(ExportFormat.TXT)
                                    }
                                )
                                ShareFormatMenuItem(
                                    label = strings.shareMdLabel,
                                    ext = ".md",
                                    isDefault = state.settings.defaultExportFormat == ExportFormat.MD,
                                    defaultBadge = strings.defaultBadge,
                                    testTag = "export_md_item",
                                    onClick = {
                                        overflowExpanded = false
                                        onShareFormat(ExportFormat.MD)
                                    }
                                )
                                ShareFormatMenuItem(
                                    label = strings.shareJsonLabel,
                                    ext = ".json",
                                    isDefault = state.settings.defaultExportFormat == ExportFormat.JSON,
                                    defaultBadge = strings.defaultBadge,
                                    testTag = "export_json_item",
                                    onClick = {
                                        overflowExpanded = false
                                        onShareFormat(ExportFormat.JSON)
                                    }
                                )
                                ShareFormatMenuItem(
                                    label = strings.shareCsvLabel,
                                    ext = ".csv",
                                    isDefault = state.settings.defaultExportFormat == ExportFormat.CSV,
                                    defaultBadge = strings.defaultBadge,
                                    testTag = "export_csv_item",
                                    onClick = {
                                        overflowExpanded = false
                                        onShareFormat(ExportFormat.CSV)
                                    }
                                )

                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = ObsidianOutlineVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteSweep,
                                                contentDescription = null,
                                                tint = ErrorRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = strings.clearAllMenu,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ErrorRed
                                            )
                                        }
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        onRequestClearAll()
                                    },
                                    modifier = Modifier.testTag("clear_all_notes_menu_item")
                                )
                            }
                        }
                    }
                }
            }

            // Collapsing Top Card Composer
            item(key = "composer", span = { GridItemSpan(2) }) {
                AnimatedContent(
                    targetState = state.composer.isExpanded,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "composerCollapse",
                    modifier = Modifier.padding(vertical = 4.dp)
                ) { expanded ->
                    if (expanded) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expanded_composer_card"),
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            EntryModeSegmentedToggle(
                                selectedMode = state.composer.mode,
                                strings = strings,
                                onSelectMode = { mode ->
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectComposerMode(mode)
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (state.composer.mode == EntryType.SCHEDULE) {
                                    Surface(
                                        onClick = { showComposerTimePicker = true },
                                        modifier = Modifier.testTag("composer_time_pill"),
                                        shape = RoundedCornerShape(999.dp),
                                        color = ObsidianSurface.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.45f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Schedule,
                                                contentDescription = null,
                                                tint = VioletPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = strings.formatTime(state.composer.timeText, state.settings.use24HourFormat),
                                                style = LumaMonoTimeStyle,
                                                color = VioletPrimary
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(1.dp))
                                }

                                Surface(
                                    onClick = {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleComposerPriority()
                                    },
                                    modifier = Modifier.testTag("composer_priority_toggle"),
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (state.composer.isPriority) {
                                        PeachPriority.copy(alpha = 0.16f)
                                    } else {
                                        ObsidianSurface.copy(alpha = 0.85f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (state.composer.isPriority) PeachPriority else ObsidianOutlineVariant.copy(alpha = 0.60f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (state.composer.isPriority) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = stringResource(R.string.cd_toggle_priority),
                                            tint = if (state.composer.isPriority) PeachPriority else ObsidianOnSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = strings.priorityLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (state.composer.isPriority) PeachPriority else ObsidianOnSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (state.composer.title.isEmpty()) {
                                    Text(
                                        text = if (state.composer.mode == EntryType.SCHEDULE) {
                                            strings.titlePlaceholderSchedule
                                        } else {
                                            strings.titlePlaceholderNote
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ObsidianOnSurfaceVariant.copy(alpha = 0.72f)
                                    )
                                }
                                BasicTextField(
                                    value = state.composer.title,
                                    onValueChange = onComposerTitleChanged,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleMedium.copy(color = ObsidianOnSurface),
                                    cursorBrush = SolidColor(VioletPrimary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("composer_title_field")
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(thickness = 0.5.dp, color = ObsidianOutlineVariant.copy(alpha = 0.35f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (state.composer.pointsText.isEmpty()) {
                                    Text(
                                        text = strings.pointsPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ObsidianOnSurfaceVariant.copy(alpha = 0.65f)
                                    )
                                }
                                BasicTextField(
                                    value = state.composer.pointsText,
                                    onValueChange = onComposerPointsChanged,
                                    minLines = 2,
                                    maxLines = 5,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianOnSurface),
                                    cursorBrush = SolidColor(VioletPrimary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                                    keyboardActions = KeyboardActions(onDone = { onCommitCard() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("composer_points_field")
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onExpandComposer(false) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("composer_collapse_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ExpandLess,
                                        contentDescription = strings.cancelBtn,
                                        tint = ObsidianOnSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Surface(
                                    onClick = {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCommitCard()
                                    },
                                    modifier = Modifier
                                        .testTag("composer_done_btn")
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = RoundedCornerShape(999.dp),
                                            ambientColor = VioletPrimaryContainer.copy(alpha = 0.50f),
                                            spotColor = VioletPrimaryContainer.copy(alpha = 0.50f)
                                        ),
                                    shape = RoundedCornerShape(999.dp),
                                    color = VioletPrimaryContainer,
                                    border = BorderStroke(1.dp, VioletOnPrimaryContainer.copy(alpha = 0.28f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = VioletOnPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.doneBtn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VioletOnPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("collapsed_composer_bar")
                                .clickable {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExpandComposer(true)
                                },
                            cornerRadius = 999.dp,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EditNote,
                                        contentDescription = null,
                                        tint = VioletPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.newCardCollapseHint,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = ObsidianOnSurfaceVariant
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(VioletPrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = stringResource(R.string.cd_add_schedule),
                                        tint = VioletOnPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Toast Feedback Pill
            if (state.feedbackToast != null) {
                item(key = "toast", span = { GridItemSpan(2) }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_toast_pill"),
                        shape = RoundedCornerShape(999.dp),
                        color = VioletPrimaryContainer,
                        shadowElevation = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.IosShare,
                                contentDescription = null,
                                tint = VioletOnPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = state.feedbackToast,
                                style = MaterialTheme.typography.labelSmall,
                                color = VioletOnPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Grid Cards with Google Keep Drag-and-Drop Reordering & Pinned Grouping
            if (orderedCards.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(2) }) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Text(
                            text = strings.emptyDayAgenda,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                }
            } else {
                if (pinnedCards.isNotEmpty()) {
                    item(key = "pinned_header", span = { GridItemSpan(2) }) {
                        Text(
                            text = strings.pinnedSectionLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = VioletPrimary,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                    items(items = pinnedCards, key = { it.id }) { card ->
                        val isBeingDragged = draggingCardId == card.id && isDraggingMoved
                        val isPressedLong = draggingCardId == card.id && !isDraggingMoved
                        val itemScale by animateFloatAsState(
                            targetValue = when {
                                isBeingDragged -> 1.05f
                                isPressedLong -> 1.02f
                                else -> 1.0f
                            },
                            label = "pinnedCardScale"
                        )
                        SquareGridNoteCard(
                            card = card,
                            use24HourFormat = state.settings.use24HourFormat,
                            isSelectionMode = isSelectionMode,
                            isSelected = card.id in state.selectedCardIds,
                            isDragging = isBeingDragged,
                            strings = strings,
                            onCardClick = { onOpenCardForEdit(card) },
                            onToggleSelection = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleCardSelection(card.id)
                            },
                            onLongDragStart = { handleLongDragStart(card.id) },
                            onLongDragMove = { delta -> handleLongDragMove(card.id, delta) },
                            onLongDragEnd = { handleLongDragEnd(card.id) },
                            onToggleDone = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleDone(card)
                            },
                            onToggleLineDone = { idx ->
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleLineDone(card, idx)
                            },
                            onTogglePriority = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePriority(card)
                            },
                            onMoveAction = { onMoveToOverallNotes(card) },
                            modifier = Modifier
                                .then(if (isBeingDragged) Modifier else Modifier.animateItem())
                                .zIndex(if (isBeingDragged) 20f else 0f)
                                .graphicsLayer {
                                    if (isBeingDragged) {
                                        translationX = dragOffset.x
                                        translationY = dragOffset.y
                                    }
                                    scaleX = itemScale
                                    scaleY = itemScale
                                }
                        )
                    }

                    if (unpinnedCards.isNotEmpty()) {
                        item(key = "others_header", span = { GridItemSpan(2) }) {
                            Text(
                                text = strings.othersSectionLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianOnSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                            )
                        }
                    }
                }

                items(items = unpinnedCards, key = { it.id }) { card ->
                    val isBeingDragged = draggingCardId == card.id && isDraggingMoved
                    val isPressedLong = draggingCardId == card.id && !isDraggingMoved
                    val itemScale by animateFloatAsState(
                        targetValue = when {
                            isBeingDragged -> 1.05f
                            isPressedLong -> 1.02f
                            else -> 1.0f
                        },
                        label = "unpinnedCardScale"
                    )
                    SquareGridNoteCard(
                        card = card,
                        use24HourFormat = state.settings.use24HourFormat,
                        isSelectionMode = isSelectionMode,
                        isSelected = card.id in state.selectedCardIds,
                        isDragging = isBeingDragged,
                        strings = strings,
                        onCardClick = { onOpenCardForEdit(card) },
                        onToggleSelection = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleCardSelection(card.id)
                        },
                        onLongDragStart = { handleLongDragStart(card.id) },
                        onLongDragMove = { delta -> handleLongDragMove(card.id, delta) },
                        onLongDragEnd = { handleLongDragEnd(card.id) },
                        onToggleDone = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleDone(card)
                        },
                        onToggleLineDone = { idx ->
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleLineDone(card, idx)
                        },
                        onTogglePriority = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePriority(card)
                        },
                        onMoveAction = { onMoveToOverallNotes(card) },
                        modifier = Modifier
                            .then(if (isBeingDragged) Modifier else Modifier.animateItem())
                            .zIndex(if (isBeingDragged) 20f else 0f)
                            .graphicsLayer {
                                if (isBeingDragged) {
                                    translationX = dragOffset.x
                                    translationY = dragOffset.y
                                }
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                    )
                }
            }
        }

        // Top Contextual Multi-Select Action Bar Overlay
        AnimatedVisibility(
            visible = isSelectionMode,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 540.dp)
        ) {
            ContextualSelectionTopBar(
                selectedCount = state.selectedCardIds.size,
                allSelectedPinned = allSelectedPinned,
                strings = strings,
                onCloseSelection = onClearSelection,
                onPinSelected = {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPinSelected()
                },
                onOpenSendFormatPicker = onOpenBatchShare,
                onDeleteSelected = onDeleteSelected
            )
        }
    }
}

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    leadingStar: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = shape,
        color = if (selected) VioletPrimaryContainer else ObsidianSurfaceLow.copy(alpha = 0.72f),
        border = if (selected) {
            BorderStroke(1.dp, VioletOnPrimaryContainer.copy(alpha = 0.28f))
        } else {
            BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
        },
        shadowElevation = if (selected) 8.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingStar) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = PeachPriority,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun ShareFormatMenuItem(
    label: String,
    ext: String,
    isDefault: Boolean,
    defaultBadge: String,
    testTag: String,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ObsidianOnSurface
                    )
                    if (isDefault) {
                        Text(
                            text = "· $defaultBadge",
                            style = MaterialTheme.typography.labelSmall,
                            color = PeachPriority
                        )
                    }
                }
                Spacer(modifier = Modifier.size(12.dp))
                Text(
                    text = ext,
                    style = LumaMonoTimeStyle,
                    color = VioletPrimary
                )
            }
        },
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    )
}
