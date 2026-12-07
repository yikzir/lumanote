package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LumaDate
import com.example.ui.DayMarkers
import com.example.ui.LumaStrings
import com.example.ui.LumaUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer

@Composable
fun KalenderScreen(
    state: LumaUiState,
    strings: LumaStrings,
    onSelectDate: (LumaDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenNotes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = state.settings.soundHapticsEnabled
    var dragDistance by remember { mutableFloatStateOf(0f) }

    val year = state.displayedMonth.year
    val month = state.displayedMonth.month
    val daysInMonth = LumaDate.daysInMonth(year, month)
    val firstOffset = LumaDate.firstDayOffsetInMonth(year, month)
    val totalCells = firstOffset + daysInMonth
    val rowsCount = (totalCells + 6) / 7

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragDistance = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragDistance += dragAmount },
                    onDragEnd = {
                        if (dragDistance < -140f) {
                            onOpenNotes()
                        }
                        dragDistance = 0f
                    }
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimal Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (state.settings.calendarSyncEnabled) {
                            strings.calendarSyncLabel
                        } else {
                            strings.calendarSyncOffLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = VioletPrimary
                    )
                    Text(
                        text = strings.formatMonthYear(state.displayedMonth, state.settings.language),
                        style = MaterialTheme.typography.displayLarge,
                        color = ObsidianOnSurface,
                        modifier = Modifier.testTag("calendar_month_title")
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonthNavButton(
                        icon = Icons.Filled.ChevronLeft,
                        contentDesc = stringResource(R.string.cd_prev_month),
                        testTag = "prev_month_btn",
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPrevMonth()
                        }
                    )
                    MonthNavButton(
                        icon = Icons.Filled.ChevronRight,
                        contentDesc = stringResource(R.string.cd_next_month),
                        testTag = "next_month_btn",
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNextMonth()
                        }
                    )
                }
            }

            // Calendar Glass Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                // Weekday Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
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

                Spacer(modifier = Modifier.height(8.dp))

                // Month Grid
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                    CalendarDayCell(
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
                                            .height(46.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(VioletPrimary)
                        )
                        Text(
                            text = strings.legendNotes,
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.size(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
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

            // Selected Day Agenda Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.formatShortDate(state.selectedDate, state.settings.language),
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianOnSurface,
                        modifier = Modifier.testTag("selected_date_agenda_title")
                    )

                    val pillShape = RoundedCornerShape(999.dp)
                    Surface(
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenNotes()
                        },
                        modifier = Modifier.testTag("open_notes_from_calendar_btn"),
                        shape = pillShape,
                        color = VioletPrimaryContainer,
                        border = BorderStroke(1.dp, VioletOnPrimaryContainer.copy(alpha = 0.25f)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = VioletOnPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = strings.openNotesBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = VioletOnPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (state.selectedDateSchedules.isEmpty()) {
                    Text(
                        text = strings.emptyDayAgenda,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ObsidianOnSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.selectedDateSchedules.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (item.timeText.isNotBlank()) {
                                            strings.formatTime(item.timeText, state.settings.use24HourFormat)
                                        } else {
                                            strings.noteBadge
                                        },
                                        style = LumaMonoTimeStyle,
                                        color = if (item.isPriority) VioletPrimary else ObsidianOnSurfaceVariant
                                    )
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (item.isDone) ObsidianOnSurfaceVariant else ObsidianOnSurface
                                    )
                                }
                                if (item.isPriority) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = strings.legendPriority,
                                        tint = PeachPriority,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (idx < state.selectedDateSchedules.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthNavButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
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
private fun CalendarDayCell(
    day: Int,
    selected: Boolean,
    markers: DayMarkers?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cellShape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(46.dp)
            .testTag("calendar_day_$day")
            .then(
                if (selected) {
                    Modifier
                        .shadow(
                            elevation = 10.dp,
                            shape = cellShape,
                            ambientColor = VioletPrimaryContainer.copy(alpha = 0.55f),
                            spotColor = VioletPrimaryContainer.copy(alpha = 0.55f)
                        )
                        .clip(cellShape)
                        .background(VioletPrimaryContainer)
                        .border(1.dp, VioletOnPrimaryContainer.copy(alpha = 0.25f), cellShape)
                } else {
                    Modifier
                        .clip(cellShape)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = day.toString(),
                style = LumaMonoTimeStyle,
                color = if (selected) VioletOnPrimaryContainer else ObsidianOnSurface
            )

            if (markers != null && (markers.hasPriority || markers.hasRegular)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (markers.hasPriority) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(PeachPriority)
                        )
                    }
                    if (markers.hasRegular) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (selected) VioletOnPrimaryContainer else VioletPrimary)
                        )
                    }
                }
            }
        }
    }
}
