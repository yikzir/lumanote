package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ExportFormat
import com.example.data.LumaDate
import com.example.data.ScheduleEntity
import com.example.ui.DayMarkers
import com.example.ui.LumaStrings
import com.example.ui.LumaUiState
import com.example.ui.ScheduleFilter
import com.example.ui.components.GlassCard
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.ScheduleBlueGlow
import com.example.ui.theme.ScheduleCyanAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer

@Composable
fun ScheduleScreen(
    state: LumaUiState,
    strings: LumaStrings,
    onSelectDate: (LumaDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectFilter: (ScheduleFilter) -> Unit,
    onCreateNewSchedule: () -> Unit,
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

    val selectedEntities = state.selectedDateSchedules.filter { it.id in state.selectedCardIds }
    val allSelectedPinned = selectedEntities.isNotEmpty() && selectedEntities.all { it.isPinned }
    val pinnedCards = orderedCards.filter { it.isPinned }
    val unpinnedCards = orderedCards.filter { !it.isPinned }
    val staggerKey = Pair(state.selectedDate, state.filter)

    val year = state.displayedMonth.year
    val month = state.displayedMonth.month
    val daysInMonth = LumaDate.daysInMonth(year, month)
    val firstOffset = LumaDate.firstDayOffsetInMonth(year, month)
    val totalCells = firstOffset + daysInMonth
    val rowsCount = (totalCells + 6) / 7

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
        modifier = modifier.fillMaxSize(),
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
                .testTag("schedule_grid_container"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Distinct Cool Cyan Header for Timeline & Calendar
            item(key = "schedule_header", span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isSelectionMode) 0f else 1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ScheduleBlueGlow.copy(alpha = 0.25f))
                                .border(1.dp, ScheduleCyanAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = stringResource(R.string.cd_calendar_month),
                                tint = ScheduleCyanAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.scheduleSectionSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = ScheduleCyanAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.formatMonthYear(state.displayedMonth, state.settings.language),
                                style = MaterialTheme.typography.displayLarge,
                                color = ObsidianOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("calendar_month_title")
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScheduleMonthNavButton(
                            icon = Icons.Filled.ChevronLeft,
                            contentDesc = stringResource(R.string.cd_prev_month),
                            testTag = "prev_month_btn",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPrevMonth()
                            }
                        )
                        ScheduleMonthNavButton(
                            icon = Icons.Filled.ChevronRight,
                            contentDesc = stringResource(R.string.cd_next_month),
                            testTag = "next_month_btn",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNextMonth()
                            }
                        )

                        Box {
                            Surface(
                                onClick = { overflowExpanded = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("share_menu_button"),
                                shape = CircleShape,
                                color = ObsidianSurfaceLow.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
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
                                ScheduleShareMenuItem(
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
                                ScheduleShareMenuItem(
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
                                ScheduleShareMenuItem(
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
                                ScheduleShareMenuItem(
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

            // Unified Calendar Glass Card
            item(key = "schedule_calendar_card", span = { GridItemSpan(2) }) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    borderColor = ScheduleCyanAccent.copy(alpha = 0.30f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        strings.weekdaysShort.forEach { dayShort ->
                            Text(
                                text = dayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianOnSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (rowIndex in 0 until rowsCount) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (colIndex in 0 until 7) {
                                    val cellIndex = rowIndex * 7 + colIndex
                                    val dayNum = cellIndex - firstOffset + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val cellDate = LumaDate(year, month, dayNum)
                                        val isSelected = cellDate == state.selectedDate
                                        val markers = state.markersByDateIso[cellDate.toIso()]
                                        ScheduleDayCell(
                                            day = dayNum,
                                            selected = isSelected,
                                            markers = markers,
                                            onClick = {
                                                if (hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onSelectDate(cellDate)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.formatShortDate(state.selectedDate, state.settings.language),
                            style = MaterialTheme.typography.titleMedium,
                            color = ScheduleCyanAccent,
                            modifier = Modifier.testTag("selected_date_agenda_title")
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ScheduleCyanAccent)
                                )
                                Text(
                                    text = strings.legendNotes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianOnSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(PeachPriority)
                                )
                                Text(
                                    text = strings.legendPriority,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianOnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Direct Full-Screen Add Schedule Bar
            item(key = "schedule_create_cta", span = { GridItemSpan(2) }) {
                val createInteraction = remember { MutableInteractionSource() }
                val isCreatePressed by createInteraction.collectIsPressedAsState()
                val createScale by animateFloatAsState(
                    targetValue = if (isCreatePressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "createSchedulePressScale"
                )
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = createScale
                            scaleY = createScale
                        }
                        .testTag("schedule_create_btn")
                        .clickable(
                            interactionSource = createInteraction,
                            indication = null
                        ) {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCreateNewSchedule()
                        },
                    cornerRadius = 999.dp,
                    borderColor = ScheduleCyanAccent.copy(alpha = 0.45f),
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
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = ScheduleCyanAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${strings.scheduleNewHint} · ${strings.formatCompactDate(state.selectedDate.toIso())}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = ObsidianOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(ScheduleBlueGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.cd_add_schedule),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Filter Chips + Priority Summary
            item(key = "schedule_filters", span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScheduleFilterChipButton(
                            label = strings.filterAll,
                            selected = state.filter == ScheduleFilter.ALL,
                            leadingStar = false,
                            testTag = "filter_all_chip",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectFilter(ScheduleFilter.ALL)
                            }
                        )
                        ScheduleFilterChipButton(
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

                    Text(
                        text = "${state.selectedDatePriorityCount} ${strings.priorityCountSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianOnSurfaceVariant,
                        modifier = Modifier.testTag("priority_summary_count")
                    )
                }
            }

            // Toast Feedback Pill
            if (state.feedbackToast != null) {
                item(key = "schedule_toast", span = { GridItemSpan(2) }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_toast_pill"),
                        shape = RoundedCornerShape(999.dp),
                        color = ScheduleBlueGlow,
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
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = state.feedbackToast,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Grid Cards for Selected Date
            if (orderedCards.isEmpty()) {
                item(key = "schedule_empty", span = { GridItemSpan(2) }) {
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
                            color = ScheduleCyanAccent,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                    itemsIndexed(items = pinnedCards, key = { _, card -> card.id }) { idx, card ->
                        val isBeingDragged = draggingCardId == card.id && isDraggingMoved
                        val isPressedLong = draggingCardId == card.id && !isDraggingMoved
                        val itemScale by animateFloatAsState(
                            targetValue = when {
                                isBeingDragged -> 1.05f
                                isPressedLong -> 1.02f
                                else -> 1.0f
                            },
                            label = "schedulePinnedScale"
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
                            onToggleLineDone = { lineIdx ->
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleLineDone(card, lineIdx)
                            },
                            onTogglePriority = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePriority(card)
                            },
                            onMoveAction = { onMoveToOverallNotes(card) },
                            entranceIndex = idx,
                            staggerKey = staggerKey,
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

                itemsIndexed(items = unpinnedCards, key = { _, card -> card.id }) { idx, card ->
                    val isBeingDragged = draggingCardId == card.id && isDraggingMoved
                    val isPressedLong = draggingCardId == card.id && !isDraggingMoved
                    val itemScale by animateFloatAsState(
                        targetValue = when {
                            isBeingDragged -> 1.05f
                            isPressedLong -> 1.02f
                            else -> 1.0f
                        },
                        label = "scheduleUnpinnedScale"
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
                        onToggleLineDone = { lineIdx ->
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleLineDone(card, lineIdx)
                        },
                        onTogglePriority = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePriority(card)
                        },
                        onMoveAction = { onMoveToOverallNotes(card) },
                        entranceIndex = pinnedCards.size + idx,
                        staggerKey = staggerKey,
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
private fun ScheduleMonthNavButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .testTag(testTag),
        shape = CircleShape,
        color = ObsidianSurfaceLow.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = ObsidianOnSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ScheduleDayCell(
    day: Int,
    selected: Boolean,
    markers: DayMarkers?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cellShape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(42.dp)
            .testTag("calendar_day_$day")
            .then(
                if (selected) {
                    Modifier
                        .shadow(
                            elevation = 10.dp,
                            shape = cellShape,
                            ambientColor = ScheduleBlueGlow.copy(alpha = 0.60f),
                            spotColor = ScheduleBlueGlow.copy(alpha = 0.60f)
                        )
                        .clip(cellShape)
                        .background(ScheduleBlueGlow)
                        .border(1.dp, ScheduleCyanAccent.copy(alpha = 0.55f), cellShape)
                } else {
                    Modifier.clip(cellShape)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = day.toString(),
                style = LumaMonoTimeStyle,
                color = if (selected) Color.White else ObsidianOnSurface
            )

            if (markers != null && (markers.hasPriority || markers.hasRegular)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (markers.hasPriority) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(PeachPriority)
                        )
                    }
                    if (markers.hasRegular) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else ScheduleCyanAccent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleFilterChipButton(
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
        color = if (selected) ScheduleBlueGlow else ObsidianSurfaceLow.copy(alpha = 0.72f),
        border = if (selected) {
            BorderStroke(1.dp, ScheduleCyanAccent.copy(alpha = 0.50f))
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
                color = if (selected) Color.White else ObsidianOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScheduleShareMenuItem(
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
