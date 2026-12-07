package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EntryType
import com.example.data.NoteCardColor
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.components.CompactCardLinkChip
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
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
                    elevation = 16.dp,
                    shape = barShape,
                    ambientColor = VioletPrimaryContainer.copy(alpha = 0.45f),
                    spotColor = VioletPrimaryContainer.copy(alpha = 0.45f)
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
                            border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f))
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
    onToggleDone: () -> Unit,
    onToggleLineDone: (Int) -> Unit,
    onTogglePriority: () -> Unit,
    onMoveAction: (() -> Unit)? = null,
    showDateOnBadge: Boolean = false,
    modifier: Modifier = Modifier
) {
    val latestSelectionMode by rememberUpdatedState(isSelectionMode)
    val latestOnCardClick by rememberUpdatedState(onCardClick)
    val latestOnToggleSelection by rememberUpdatedState(onToggleSelection)
    val latestDragStart by rememberUpdatedState(onLongDragStart)
    val latestDragMove by rememberUpdatedState(onLongDragMove)
    val latestDragEnd by rememberUpdatedState(onLongDragEnd)

    val entryType = card.parsedEntryType()
    val lines = card.parsedBodyLines()
    val palette = noteCardPalette(card.parsedCardColor())
    val cardShape = RoundedCornerShape(22.dp)

    val elevationDp by animateDpAsState(
        targetValue = if (isDragging) 24.dp else 12.dp,
        label = "cardElevation"
    )

    val borderStrokeWidth = when {
        isSelected -> 2.4.dp
        isDragging -> 1.8.dp
        else -> 1.dp
    }
    val borderBrush = when {
        isSelected -> Brush.linearGradient(listOf(VioletPrimary, VioletPrimary))
        isDragging -> Brush.linearGradient(listOf(VioletPrimary.copy(alpha = 0.85f), PeachPriority.copy(alpha = 0.65f)))
        else -> Brush.verticalGradient(
            colors = listOf(
                palette.accentBorder.copy(alpha = if (card.parsedCardColor() == NoteCardColor.DEFAULT) 0.28f else 0.60f),
                ObsidianOutlineVariant.copy(alpha = 0.50f)
            )
        )
    }

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("grid_note_card_${card.id}")
            .shadow(
                elevation = elevationDp,
                shape = cardShape,
                ambientColor = if (isDragging || isSelected) VioletPrimaryContainer.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.55f),
                spotColor = if (isDragging || isSelected) VioletPrimaryContainer.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.55f)
            )
            .clip(cardShape)
            .border(borderStrokeWidth, borderBrush, cardShape)
            .pointerInput(card.id) {
                detectTapGestures(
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
        color = palette.surface.copy(alpha = if (isDragging) 0.92f else 0.78f),
        contentColor = ObsidianOnSurface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
            // Top Row: Badge + Pin/Select/Star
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
                            color = VioletPrimaryContainer.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.35f))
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
                            color = ObsidianSurfaceHigh.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.45f))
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
                                border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f))
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (card.isDone) {
                                                    Icons.Outlined.CheckCircle
                                                } else {
                                                    Icons.Filled.CheckCircle
                                                },
                                                contentDescription = null,
                                                tint = VioletPrimary,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Text(
                                                text = if (card.isDone) {
                                                    strings.markUndoneAction
                                                } else {
                                                    strings.markDoneAction
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ObsidianOnSurface
                                            )
                                        }
                                    },
                                    onClick = {
                                        cardMenuExpanded = false
                                        onToggleDone()
                                    },
                                    modifier = Modifier.testTag("schedule_check_${card.id}")
                                )
                                if (onMoveAction != null) {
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

            // Middle Body: Clean Card Title + Checklist or Clean Note Body Preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 8.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (card.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (card.isDone) ObsidianOnSurfaceVariant else ObsidianOnSurface,
                    maxLines = if (lines.isEmpty()) 4 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                if (lines.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        lines.take(3).forEachIndexed { idx, line ->
                            if (line.isChecklist) {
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
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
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
                                                modifier = Modifier.size(8.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = line.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (line.isDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (line.isDone) {
                                            ObsidianOnSurfaceVariant.copy(alpha = 0.65f)
                                        } else {
                                            ObsidianOnSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                val cleanLine = line.text
                                    .removePrefix("# ")
                                    .replace("**", "")
                                    .replace("*", "")
                                Text(
                                    text = cleanLine,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianOnSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

                if (lines.size > 3) {
                    Text(
                        text = "+${lines.size - 3} ${strings.morePointsSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletPrimary.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                } else if (card.linkUrl.isNotBlank()) {
                    CompactCardLinkChip(
                        linkUrl = card.linkUrl,
                        linkTitle = card.linkTitle,
                        linkDomain = card.linkDomain
                    )
                } else {
                    Spacer(modifier = Modifier.size(1.dp))
                }
            }
        }
    }
}
