package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.R
import com.example.data.EntryType
import com.example.data.NoteCardColor
import com.example.data.RichTextCodec
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.components.CompactCardLinkChip
import com.example.ui.components.SnappyEase
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GlassCardSurface
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.VioletOnPrimary
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import com.example.ui.theme.noteCardPalette

@Composable
fun ContextualSelectionTopBar(
    selectedCount: Int,
    allSelectedPinned: Boolean,
    strings: LumaStrings,
    onCloseSelection: () -> Unit,
    onPinSelected: () -> Unit,
    onOpenSendFormatPicker: () -> Unit,
    onDeleteSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    var overflowExpanded by remember { mutableStateOf(false) }
    val barShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("contextual_selection_bar")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = barShape,
                    ambientColor = VioletPrimaryContainer.copy(alpha = 0.40f),
                    spotColor = VioletPrimaryContainer.copy(alpha = 0.40f)
                ),
            shape = barShape,
            color = ObsidianSurfaceLow.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.50f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCloseSelection,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("selection_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.cancelBtn,
                            tint = ObsidianOnSurface
                        )
                    }

                    Text(
                        text = "$selectedCount ${strings.selectedSuffix}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianOnSurface,
                        modifier = Modifier.testTag("selection_count_text")
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPinSelected,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("selection_pin_btn")
                    ) {
                        Icon(
                            imageVector = if (allSelectedPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (allSelectedPinned) strings.unpinAction else strings.pinAction,
                            tint = if (allSelectedPinned) VioletPrimary else ObsidianOnSurface
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { overflowExpanded = true },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("selection_overflow_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.cd_share_menu),
                                tint = ObsidianOnSurface
                            )
                        }

                        DropdownMenu(
                            expanded = overflowExpanded,
                            onDismissRequest = { overflowExpanded = false },
                            containerColor = ObsidianSurface.copy(alpha = 0.97f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, GlassCardBorder)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = null,
                                            tint = VioletPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = strings.sendAction,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ObsidianOnSurface
                                        )
                                    }
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onOpenSendFormatPicker()
                                },
                                modifier = Modifier.testTag("selection_menu_send")
                            )

                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = null,
                                            tint = ErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = strings.deleteAction,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ErrorRed
                                        )
                                    }
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onDeleteSelected()
                                },
                                modifier = Modifier.testTag("selection_menu_delete")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SquareGridNoteCard(
    card: ScheduleEntity,
    use24HourFormat: Boolean,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    isDragging: Boolean,
    strings: LumaStrings,
    onCardClick: () -> Unit,
    onToggleSelection: () -> Unit,
    onLongDragStart: () -> Unit,
    onLongDragMove: (Offset) -> Unit,
    onLongDragEnd: () -> Unit,
    onToggleLineDone: (Int) -> Unit,
    onTogglePriority: () -> Unit,
    onMoveAction: (() -> Unit)? = null,
    showDateOnBadge: Boolean = false,
    entranceIndex: Int = 0,
    staggerKey: Any? = null,
    modifier: Modifier = Modifier
) {
    val latestSelectionMode by rememberUpdatedState(isSelectionMode)
    val latestOnCardClick by rememberUpdatedState(onCardClick)
    val latestOnToggleSelection by rememberUpdatedState(onToggleSelection)
    val latestDragStart by rememberUpdatedState(onLongDragStart)
    val latestDragMove by rememberUpdatedState(onLongDragMove)
    val latestDragEnd by rememberUpdatedState(onLongDragEnd)

    val entryType = card.parsedEntryType()
    val lines = remember(card.bodyLinesJson) { card.parsedBodyLines() }
    val cardColorEnum = card.parsedCardColor()
    val palette = noteCardPalette(cardColorEnum)
    val cardShape = RoundedCornerShape(20.dp)

    val elevationDp by animateDpAsState(
        targetValue = if (isDragging) 18.dp else 4.dp,
        animationSpec = tween(durationMillis = 150, easing = SnappyEase),
        label = "cardElevation"
    )
    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !isDragging) 0.97f else 1f,
        animationSpec = tween(durationMillis = 110, easing = SnappyEase),
        label = "cardPressScale"
    )
    val entranceProgress = remember(card.id, staggerKey) { Animatable(0f) }
    LaunchedEffect(card.id, staggerKey) {
        val staggerDelayMs = (entranceIndex.coerceIn(0, 2)) * 5L
        if (staggerDelayMs > 0L) delay(staggerDelayMs)
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 160, easing = SnappyEase)
        )
    }

    val borderStrokeWidth = when {
        isSelected -> 2.dp
        isDragging -> 1.6.dp
        else -> 1.dp
    }
    val borderBrush = when {
        isSelected -> Brush.linearGradient(listOf(VioletPrimary, VioletPrimary))
        isDragging -> Brush.linearGradient(listOf(VioletPrimary.copy(alpha = 0.85f), VioletPrimary.copy(alpha = 0.55f)))
        cardColorEnum == NoteCardColor.DEFAULT -> Brush.linearGradient(listOf(GlassCardBorder, GlassCardBorder))
        else -> Brush.linearGradient(listOf(palette.accentBorder, GlassCardBorder))
    }
    val cardBackground = if (cardColorEnum == NoteCardColor.DEFAULT) {
        GlassCardSurface
    } else {
        palette.surface.copy(alpha = if (isDragging) 0.92f else 0.78f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .graphicsLayer {
                val p = entranceProgress.value
                alpha = p
                translationY = (1f - p) * 6.dp.toPx()
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("grid_note_card_${card.id}")
            .shadow(
                elevation = elevationDp,
                shape = cardShape,
                ambientColor = if (isDragging || isSelected) VioletPrimaryContainer.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.35f),
                spotColor = if (isDragging || isSelected) VioletPrimaryContainer.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.35f)
            )
            .clip(cardShape)
            .border(borderStrokeWidth, borderBrush, cardShape)
            .pointerInput(card.id) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            isPressed = false
                        }
                    },
                    onTap = {
                        if (latestSelectionMode) {
                            latestOnToggleSelection()
                        } else {
                            latestOnCardClick()
                        }
                    }
                )
            }
            .pointerInput(card.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { latestDragStart() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        latestDragMove(dragAmount)
                    },
                    onDragEnd = { latestDragEnd() },
                    onDragCancel = { latestDragEnd() }
                )
            },
        shape = cardShape,
        color = cardBackground,
        contentColor = ObsidianOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Badge + Pin/Select/Star/Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    val compactDate = if (showDateOnBadge && card.dateIso.isNotBlank()) {
                        strings.formatCompactDate(card.dateIso)
                    } else {
                        ""
                    }
                    if (entryType == EntryType.SCHEDULE && card.timeText.isNotBlank()) {
                        val timeStr = strings.formatTime(card.timeText, use24HourFormat)
                        val badgeLabel = if (compactDate.isNotEmpty()) "$compactDate · $timeStr" else timeStr
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VioletPrimaryContainer.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.38f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = badgeLabel,
                                    style = LumaMonoTimeStyle,
                                    color = VioletPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        val noteBadgeLabel = when {
                            compactDate.isNotEmpty() -> compactDate
                            showDateOnBadge && card.isOverallNote() -> strings.undatedBadge
                            else -> strings.noteBadge
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = GlassCardSurface,
                            border = BorderStroke(1.dp, GlassCardBorder)
                        ) {
                            Text(
                                text = noteBadgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianOnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (card.isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = strings.pinAction,
                            tint = VioletPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                if (isSelectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelected) VioletPrimary else ObsidianOnSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .size(20.dp)
                            .testTag("card_selection_indicator_${card.id}")
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onTogglePriority,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("schedule_star_${card.id}")
                        ) {
                            Icon(
                                imageVector = if (card.isPriority) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(R.string.cd_toggle_priority),
                                tint = if (card.isPriority) PeachPriority else ObsidianOnSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (onMoveAction != null) {
                            var cardMenuExpanded by remember { mutableStateOf(false) }
                            Box {
                                IconButton(
                                    onClick = { cardMenuExpanded = true },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .testTag("card_more_${card.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = strings.cardMoreMenuCd,
                                        tint = ObsidianOnSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = cardMenuExpanded,
                                    onDismissRequest = { cardMenuExpanded = false },
                                    containerColor = ObsidianSurface.copy(alpha = 0.97f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, GlassCardBorder)
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (card.isOverallNote()) {
                                                        Icons.Filled.CalendarMonth
                                                    } else {
                                                        Icons.Filled.StickyNote2
                                                    },
                                                    contentDescription = null,
                                                    tint = VioletPrimary,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Text(
                                                    text = if (card.isOverallNote()) {
                                                        strings.moveToScheduleAction
                                                    } else {
                                                        strings.moveToOverallAction
                                                    },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = ObsidianOnSurface
                                                )
                                            }
                                        },
                                        onClick = {
                                            cardMenuExpanded = false
                                            onMoveAction()
                                        },
                                        modifier = Modifier.testTag("card_move_action_${card.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Masonry Body: Clean Title + Rich Formatted Text / Checklist / Bullets
            if (card.title.isNotBlank()) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (card.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (card.isDone) ObsidianOnSurfaceVariant else ObsidianOnSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val previewLimit = 6
            if (lines.isNotEmpty()) {
                val visibleLines = lines.take(previewLimit)
                val singlePlainParagraph = visibleLines.size == 1 && !visibleLines.first().isChecklist && !visibleLines.first().isBullet
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    visibleLines.forEachIndexed { idx, line ->
                        val annotatedLine = remember(line.text) {
                            RichTextCodec.toAnnotatedString(line.text)
                        }
                        when {
                            line.isChecklist -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .then(
                                            if (!isSelectionMode) {
                                                Modifier.clickable(role = Role.Checkbox) { onToggleLineDone(idx) }
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(vertical = 1.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 3.dp)
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(if (line.isDone) VioletPrimary else Color.Transparent)
                                            .border(
                                                1.4.dp,
                                                if (line.isDone) VioletPrimary else ObsidianOutlineVariant,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (line.isDone) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = VioletOnPrimary,
                                                modifier = Modifier.size(9.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = annotatedLine,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (line.isDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (line.isDone) {
                                            ObsidianOnSurfaceVariant.copy(alpha = 0.65f)
                                        } else {
                                            ObsidianOnSurfaceVariant
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            line.isBullet -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp, start = 2.dp)
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(VioletPrimary)
                                    )
                                    Text(
                                        text = annotatedLine,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ObsidianOnSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            else -> {
                                Text(
                                    text = annotatedLine,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianOnSurfaceVariant,
                                    maxLines = if (singlePlainParagraph) 8 else 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (lines.size > previewLimit) {
                Text(
                    text = "+${lines.size - previewLimit} ${strings.morePointsSuffix}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VioletPrimary.copy(alpha = 0.90f),
                    maxLines = 1
                )
            }

            if (card.linkUrl.isNotBlank()) {
                CompactCardLinkChip(
                    linkUrl = card.linkUrl,
                    linkTitle = card.linkTitle,
                    linkDomain = card.linkDomain
                )
            }
        }
    }
}
