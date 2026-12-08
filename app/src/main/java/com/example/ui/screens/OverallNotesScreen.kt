package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.StickyNote2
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ExportFormat
import com.example.data.LumaDate
import com.example.data.NoteCardColor
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.LumaUiState
import com.example.ui.OverallFilterType
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderPill
import com.example.ui.components.LumaBrandIcon
import com.example.ui.components.SnappyEase
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GlassCardSurface
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import com.example.ui.theme.noteCardPalette
import java.util.Calendar

@Composable
fun OverallNotesScreen(
    state: LumaUiState,
    strings: LumaStrings,
    onOpenReminder: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onSelectFilterType: (OverallFilterType) -> Unit,
    onSelectColorFilter: (NoteCardColor?) -> Unit,
    onCreateNewNote: () -> Unit,
    onOpenCardForEdit: (ScheduleEntity) -> Unit,
    onRequestMoveToSchedule: (ScheduleEntity) -> Unit,
    onMoveToOverallNotes: (ScheduleEntity) -> Unit,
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
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = state.settings.soundHapticsEnabled

    val isSelectionMode = state.selectedCardIds.isNotEmpty()
    BackHandler(enabled = isSelectionMode) {
        onClearSelection()
    }

    val currentHour = remember(state.activeTab, state.settings.userName, state.settings.language) {
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    val gridState = rememberLazyStaggeredGridState()
    var orderedCards by remember { mutableStateOf(state.filteredOverallNotes) }
    var draggingCardId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var isDraggingMoved by remember { mutableStateOf(false) }
    var totalDragDistance by remember { mutableFloatStateOf(0f) }
    var swapLocked by remember { mutableStateOf(false) }

    LaunchedEffect(state.filteredOverallNotes) {
        if (draggingCardId == null) {
            orderedCards = state.filteredOverallNotes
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

    val selectedEntities = state.overallNotes.filter { it.id in state.selectedCardIds }
    val allSelectedPinned = selectedEntities.isNotEmpty() && selectedEntities.all { it.isPinned }
    val pinnedCards = orderedCards.filter { it.isPinned }
    val unpinnedCards = orderedCards.filter { !it.isPinned }
    val staggerKey = Triple(state.overallFilterType, state.overallColorFilter, state.overallSearchQuery)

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
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("overall_notes_grid"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp),
            verticalItemSpacing = 12.dp,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Greeting + Overall Notes Header (merged directly at top of Home)
            item(key = "overall_header", span = StaggeredGridItemSpan.FullLine) {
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
                        LumaBrandIcon(size = 42.dp, cornerRadius = 12.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${strings.formatShortDate(LumaDate.today(), state.settings.language)} · ${state.overallNotes.size} ${strings.noteBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VioletPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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

            // Sleek Minimal Quick Search Bar
            item(key = "overall_search", span = StaggeredGridItemSpan.FullLine) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("overall_search_container"),
                    shape = RoundedCornerShape(999.dp),
                    color = GlassCardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (state.overallSearchQuery.isNotBlank()) {
                            VioletPrimary.copy(alpha = 0.65f)
                        } else {
                            GlassCardBorder
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.overallSearchQuery.isEmpty()) {
                                Text(
                                    text = strings.overallSearchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianOnSurfaceVariant.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = state.overallSearchQuery,
                                onValueChange = onSearchQueryChanged,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianOnSurface),
                                cursorBrush = SolidColor(VioletPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("overall_search_field")
                            )
                        }
                        if (state.overallSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChanged("") },
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("overall_search_clear_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = strings.cancelBtn,
                                    tint = ObsidianOnSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Horizontally Scrollable Smart Filter Chips
            item(key = "overall_filters", span = StaggeredGridItemSpan.FullLine) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OverallFilterChip(
                        label = strings.filterAll,
                        icon = null,
                        selected = state.overallFilterType == OverallFilterType.ALL && state.overallColorFilter == null,
                        testTag = "overall_filter_all",
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectFilterType(OverallFilterType.ALL)
                            if (state.overallColorFilter != null) onSelectColorFilter(null)
                        }
                    )
                    OverallFilterChip(
                        label = strings.filterChecklists,
                        icon = Icons.Filled.CheckBox,
                        selected = state.overallFilterType == OverallFilterType.CHECKLISTS,
                        testTag = "overall_filter_checklists",
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectFilterType(
                                if (state.overallFilterType == OverallFilterType.CHECKLISTS) {
                                    OverallFilterType.ALL
                                } else {
                                    OverallFilterType.CHECKLISTS
                                }
                            )
                        }
                    )
                    OverallFilterChip(
                        label = strings.filterLinks,
                        icon = Icons.Filled.Link,
                        selected = state.overallFilterType == OverallFilterType.LINKS,
                        testTag = "overall_filter_links",
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectFilterType(
                                if (state.overallFilterType == OverallFilterType.LINKS) {
                                    OverallFilterType.ALL
                                } else {
                                    OverallFilterType.LINKS
                                }
                            )
                        }
                    )
                    OverallFilterChip(
                        label = strings.filterUndated,
                        icon = Icons.Filled.StickyNote2,
                        selected = state.overallFilterType == OverallFilterType.UNDATED,
                        testTag = "overall_filter_undated",
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectFilterType(
                                if (state.overallFilterType == OverallFilterType.UNDATED) {
                                    OverallFilterType.ALL
                                } else {
                                    OverallFilterType.UNDATED
                                }
                            )
                        }
                    )

                    if (state.overallUsedColors.isNotEmpty()) {
                        state.overallUsedColors.forEach { colorOption ->
                            val palette = noteCardPalette(colorOption)
                            val selected = state.overallColorFilter == colorOption
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(palette.swatch)
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) VioletPrimary else GlassCardBorder,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectColorFilter(colorOption)
                                    }
                                    .testTag("overall_color_chip_${colorOption.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Direct Full-Screen Create Note Bar (eliminates cramped half-dropdown friction)
            item(key = "overall_create_cta", span = StaggeredGridItemSpan.FullLine) {
                val createInteraction = remember { MutableInteractionSource() }
                val isCreatePressed by createInteraction.collectIsPressedAsState()
                val createScale by animateFloatAsState(
                    targetValue = if (isCreatePressed) 0.97f else 1f,
                    animationSpec = tween(durationMillis = 100, easing = SnappyEase),
                    label = "createNotePressScale"
                )
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = createScale
                            scaleY = createScale
                        }
                        .testTag("overall_create_note_btn")
                        .clickable(
                            interactionSource = createInteraction,
                            indication = null
                        ) {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCreateNewNote()
                        },
                    cornerRadius = 999.dp,
                    borderColor = VioletPrimary.copy(alpha = 0.45f),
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
                                imageVector = Icons.Filled.StickyNote2,
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.overallNewNoteHint,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ObsidianOnSurface
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(VioletPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = strings.overallNewNoteHint,
                                tint = VioletOnPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Toast Feedback Pill
            if (state.feedbackToast != null) {
                item(key = "overall_toast", span = StaggeredGridItemSpan.FullLine) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("overall_toast_pill"),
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

            // Empty or Masonry Grid Content
            if (orderedCards.isEmpty()) {
                item(key = "overall_empty", span = StaggeredGridItemSpan.FullLine) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        val isFiltered = state.overallSearchQuery.isNotBlank() ||
                            state.overallFilterType != OverallFilterType.ALL ||
                            state.overallColorFilter != null
                        Text(
                            text = if (isFiltered) strings.overallEmptyFilterState else strings.overallEmptyState,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                }
            } else {
                if (pinnedCards.isNotEmpty()) {
                    item(key = "overall_pinned_header", span = StaggeredGridItemSpan.FullLine) {
                        Text(
                            text = strings.pinnedSectionLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = VioletPrimary,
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
                            label = "overallPinnedScale"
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
                            onMoveAction = {
                                if (card.isOverallNote()) {
                                    onRequestMoveToSchedule(card)
                                } else {
                                    onMoveToOverallNotes(card)
                                }
                            },
                            showDateOnBadge = true,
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
                        item(key = "overall_others_header", span = StaggeredGridItemSpan.FullLine) {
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
                        label = "overallUnpinnedScale"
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
                        onMoveAction = {
                            if (card.isOverallNote()) {
                                onRequestMoveToSchedule(card)
                            } else {
                                onMoveToOverallNotes(card)
                            }
                        },
                        showDateOnBadge = true,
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
            enter = fadeIn(tween(150, easing = SnappyEase)) + slideInVertically(tween(150, easing = SnappyEase)) { -it / 2 },
            exit = fadeOut(tween(120, easing = SnappyEase)) + slideOutVertically(tween(120, easing = SnappyEase)) { -it / 2 },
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
private fun OverallFilterChip(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = shape,
        color = if (selected) VioletPrimaryContainer else GlassCardSurface,
        border = if (selected) {
            BorderStroke(1.dp, VioletPrimary)
        } else {
            BorderStroke(1.dp, GlassCardBorder)
        },
        shadowElevation = if (selected) 8.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) VioletOnPrimaryContainer else VioletPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
