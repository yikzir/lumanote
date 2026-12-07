package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.example.data.AppLanguage
import com.example.data.EntryType
import com.example.data.ExportFormat
import com.example.data.LumaDate
import com.example.data.ScheduleEntity
import com.example.ui.LumaStrings
import com.example.ui.components.LumaBrandIcon
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import java.util.Locale

@Composable
fun NamePromptDialog(
    initialName: String,
    strings: LumaStrings,
    onDismiss: () -> Unit,
    onSaveName: (String) -> Unit
) {
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    val shape = RoundedCornerShape(24.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, VioletPrimary.copy(alpha = 0.35f), shape)
                .testTag("name_prompt_dialog"),
            shape = shape,
            color = ObsidianSurfaceLow.copy(alpha = 0.97f)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LumaBrandIcon(size = 44.dp, cornerRadius = 12.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.namePromptTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianOnSurface
                        )
                        Text(
                            text = strings.namePromptSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.40f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        if (nameInput.isEmpty()) {
                            Text(
                                text = strings.namePromptPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ObsidianOnSurfaceVariant.copy(alpha = 0.65f)
                            )
                        }
                        BasicTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianOnSurface),
                            cursorBrush = SolidColor(VioletPrimary),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = {
                                if (nameInput.isNotBlank()) onSaveName(nameInput)
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_prompt_input")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("name_prompt_skip_btn")
                    ) {
                        Text(
                            text = strings.namePromptSkip,
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(
                        onClick = { onSaveName(nameInput) },
                        enabled = nameInput.isNotBlank(),
                        modifier = Modifier.testTag("name_prompt_save_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VioletPrimaryContainer,
                            contentColor = VioletOnPrimaryContainer
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = strings.namePromptSave,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BatchShareFormatDialog(
    selectedCount: Int,
    defaultFormat: ExportFormat,
    strings: LumaStrings,
    onDismiss: () -> Unit,
    onExportFormat: (ExportFormat) -> Unit,
    onCopyToClipboard: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f), shape)
                .testTag("batch_share_format_dialog"),
            shape = shape,
            color = ObsidianSurfaceLow.copy(alpha = 0.97f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(VioletPrimaryContainer.copy(alpha = 0.30f))
                            .border(1.dp, VioletPrimary.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.IosShare,
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.sendDialogTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianOnSurface
                        )
                        Text(
                            text = "$selectedCount ${strings.selectedSuffix}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = ObsidianOutlineVariant.copy(alpha = 0.40f))

                ExportOptionRow(
                    label = strings.shareTxtLabel,
                    ext = ".txt",
                    isDefault = defaultFormat == ExportFormat.TXT,
                    defaultBadge = strings.defaultBadge,
                    testTag = "share_format_txt_btn",
                    onClick = { onExportFormat(ExportFormat.TXT) }
                )
                ExportOptionRow(
                    label = strings.shareMdLabel,
                    ext = ".md",
                    isDefault = defaultFormat == ExportFormat.MD,
                    defaultBadge = strings.defaultBadge,
                    testTag = "share_format_md_btn",
                    onClick = { onExportFormat(ExportFormat.MD) }
                )
                Surface(
                    onClick = onCopyToClipboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_format_copy_btn"),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.copyClipboardLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                ExportOptionRow(
                    label = strings.shareJsonLabel,
                    ext = ".json",
                    isDefault = defaultFormat == ExportFormat.JSON,
                    defaultBadge = strings.defaultBadge,
                    testTag = "share_format_json_btn",
                    onClick = { onExportFormat(ExportFormat.JSON) }
                )
                ExportOptionRow(
                    label = strings.shareCsvLabel,
                    ext = ".csv",
                    isDefault = defaultFormat == ExportFormat.CSV,
                    defaultBadge = strings.defaultBadge,
                    testTag = "share_format_csv_btn",
                    onClick = { onExportFormat(ExportFormat.CSV) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = strings.cancelBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportOptionRow(
    label: String,
    ext: String,
    isDefault: Boolean,
    defaultBadge: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (isDefault) VioletPrimaryContainer.copy(alpha = 0.25f) else ObsidianSurface.copy(alpha = 0.85f),
        border = BorderStroke(
            1.dp,
            if (isDefault) VioletPrimary.copy(alpha = 0.45f) else ObsidianOutlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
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
            Text(
                text = ext,
                style = LumaMonoTimeStyle,
                color = VioletPrimary
            )
        }
    }
}

@Composable
fun ClearAllConfirmDialog(
    dateLabel: String,
    strings: LumaStrings,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f), shape)
                .testTag("clear_all_confirm_dialog"),
            shape = shape,
            color = ObsidianSurfaceLow.copy(alpha = 0.96f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ErrorContainer.copy(alpha = 0.45f))
                            .border(1.dp, ErrorRed.copy(alpha = 0.40f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.clearConfirmTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianOnSurface
                    )
                }

                Text(
                    text = "${strings.clearConfirmBodyPrefix} $dateLabel?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ObsidianOnSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("clear_all_cancel_btn")
                    ) {
                        Text(
                            text = strings.cancelBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.testTag("clear_all_confirm_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ErrorContainer,
                            contentColor = OnErrorContainer
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = strings.clearConfirmAction,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MarkCardDoneConfirmDialog(
    uncheckedCount: Int,
    language: com.example.data.AppLanguage,
    strings: LumaStrings,
    onDismiss: () -> Unit,
    onConfirmKeepAsIs: () -> Unit,
    onConfirmCheckAll: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, VioletPrimary.copy(alpha = 0.40f), shape)
                .testTag("mark_done_confirm_dialog"),
            shape = shape,
            color = ObsidianSurfaceLow.copy(alpha = 0.97f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(VioletPrimaryContainer.copy(alpha = 0.35f))
                            .border(1.dp, VioletPrimary.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.markDoneConfirmTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianOnSurface
                    )
                }

                Text(
                    text = strings.formatMarkDoneRemaining(uncheckedCount, language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ObsidianOnSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onConfirmKeepAsIs,
                        modifier = Modifier.testTag("mark_done_no_btn")
                    ) {
                        Text(
                            text = strings.markDoneConfirmNo,
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.size(6.dp))
                    Button(
                        onClick = onConfirmCheckAll,
                        modifier = Modifier.testTag("mark_done_yes_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VioletPrimaryContainer,
                            contentColor = VioletOnPrimaryContainer
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = strings.markDoneConfirmYes,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassTimePickerDialog(
    initialTime: String,
    use24HourFormat: Boolean,
    strings: LumaStrings,
    onToggleTimeFormat: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onTimeSelected: (String) -> Unit
) {
    val parts = initialTime.split(":")
    var hour24 by remember { mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9) }
    var minute by remember { mutableIntStateOf(parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0) }
    var presetPulse by remember { mutableIntStateOf(0) }
    val presets = listOf("07:00", "08:30", "09:00", "10:30", "13:00", "15:00", "19:00", "21:00")
    val canonicalNow = String.format(Locale.US, "%02d:%02d", hour24, minute)

    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutlineVariant.copy(alpha = 0.70f), shape)
                .testTag("glass_time_picker_dialog"),
            shape = shape,
            color = ObsidianSurfaceLow.copy(alpha = 0.96f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.pickTimeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianOnSurface
                    )
                    Text(
                        text = strings.formatTime(canonicalNow, use24HourFormat),
                        style = LumaMonoTimeStyle,
                        color = VioletPrimary,
                        modifier = Modifier.testTag("time_picker_live_preview")
                    )
                }

                // Subtle 24h vs 12h Time Format Selector
                TimeFormatSegmentedToggle(
                    use24Hour = use24HourFormat,
                    label24 = strings.timeFormat24Option,
                    label12 = strings.timeFormat12Option,
                    onSelect24Hour = onToggleTimeFormat
                )

                // Scrollable Wheel Time Picker
                key(use24HourFormat) {
                    if (use24HourFormat) {
                        val hourItems = remember { (0..23).map { String.format(Locale.US, "%02d", it) } }
                        val minuteItems = remember { (0..59).map { String.format(Locale.US, "%02d", it) } }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("time_wheel_row_24h"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScrollableWheelColumn(
                                items = hourItems,
                                selectedIndex = hour24,
                                pulseKey = presetPulse,
                                width = 76.dp,
                                testTag = "wheel_hour_24",
                                onSelectedIndexChanged = { idx -> hour24 = idx }
                            )
                            Text(
                                text = ":",
                                style = MaterialTheme.typography.headlineMedium,
                                color = VioletPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            ScrollableWheelColumn(
                                items = minuteItems,
                                selectedIndex = minute,
                                pulseKey = presetPulse,
                                width = 76.dp,
                                testTag = "wheel_minute",
                                onSelectedIndexChanged = { idx -> minute = idx }
                            )
                        }
                    } else {
                        val hour12Items = remember { (1..12).map { it.toString() } }
                        val minuteItems = remember { (0..59).map { String.format(Locale.US, "%02d", it) } }
                        val amPmItems = remember { listOf("AM", "PM") }

                        val currentIsPm = hour24 >= 12
                        val currentHour12Index = when {
                            hour24 == 0 -> 11 // "12"
                            hour24 > 12 -> hour24 - 13
                            else -> hour24 - 1
                        }.coerceIn(0, 11)
                        val currentAmPmIndex = if (currentIsPm) 1 else 0

                        fun updateFrom12Hour(hour12Idx: Int, amPmIdx: Int) {
                            val hour12Value = hour12Idx + 1 // 1..12
                            val isPm = amPmIdx == 1
                            hour24 = when {
                                !isPm && hour12Value == 12 -> 0
                                !isPm -> hour12Value
                                isPm && hour12Value == 12 -> 12
                                else -> hour12Value + 12
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("time_wheel_row_12h"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScrollableWheelColumn(
                                items = hour12Items,
                                selectedIndex = currentHour12Index,
                                pulseKey = presetPulse,
                                width = 66.dp,
                                testTag = "wheel_hour_12",
                                onSelectedIndexChanged = { idx ->
                                    updateFrom12Hour(idx, if (hour24 >= 12) 1 else 0)
                                }
                            )
                            Text(
                                text = ":",
                                style = MaterialTheme.typography.headlineMedium,
                                color = VioletPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            ScrollableWheelColumn(
                                items = minuteItems,
                                selectedIndex = minute,
                                pulseKey = presetPulse,
                                width = 66.dp,
                                testTag = "wheel_minute",
                                onSelectedIndexChanged = { idx -> minute = idx }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ScrollableWheelColumn(
                                items = amPmItems,
                                selectedIndex = currentAmPmIndex,
                                pulseKey = presetPulse,
                                width = 64.dp,
                                testTag = "wheel_ampm",
                                onSelectedIndexChanged = { idx ->
                                    val h12Idx = when {
                                        hour24 == 0 -> 11
                                        hour24 > 12 -> hour24 - 13
                                        else -> hour24 - 1
                                    }.coerceIn(0, 11)
                                    updateFrom12Hour(h12Idx, idx)
                                }
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val selected = canonicalNow == preset
                        Surface(
                            onClick = {
                                val p = preset.split(":")
                                hour24 = p[0].toInt()
                                minute = p[1].toInt()
                                presetPulse++
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) VioletPrimaryContainer else ObsidianSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) VioletOnPrimaryContainer.copy(alpha = 0.30f) else ObsidianOutlineVariant.copy(alpha = 0.50f)
                            )
                        ) {
                            Text(
                                text = strings.formatTime(preset, use24HourFormat),
                                style = LumaMonoTimeStyle,
                                color = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = strings.cancelBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(
                        onClick = { onTimeSelected(canonicalNow) },
                        modifier = Modifier.testTag("time_picker_save_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VioletPrimaryContainer,
                            contentColor = VioletOnPrimaryContainer
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = strings.saveBtn,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollableWheelColumn(
    items: List<String>,
    selectedIndex: Int,
    pulseKey: Int,
    width: Dp,
    testTag: String,
    onSelectedIndexChanged: (Int) -> Unit
) {
    val itemHeight = 44.dp
    val clampedInitial = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = clampedInitial)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()

    val centeredIndex by remember(items.size) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                clampedInitial
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { info ->
                    abs((info.offset + info.size / 2) - viewportCenter)
                }?.index ?: clampedInitial
            }
        }
    }

    LaunchedEffect(listState, items.size) {
        snapshotFlow { centeredIndex }
            .distinctUntilChanged()
            .collect { idx ->
                if (idx in items.indices) {
                    onSelectedIndexChanged(idx)
                }
            }
    }

    LaunchedEffect(pulseKey) {
        if (pulseKey > 0) {
            val target = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
            if (centeredIndex != target) {
                listState.animateScrollToItem(target)
            }
        }
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(itemHeight * 3)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurface.copy(alpha = 0.72f))
            .border(1.dp, ObsidianOutlineVariant.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        // Center selection highlight band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .height(itemHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(VioletPrimaryContainer.copy(alpha = 0.24f))
                .border(1.dp, VioletPrimary.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * 3)
        ) {
            items(count = items.size, key = { it }) { index ->
                val isCentered = index == centeredIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable {
                            scope.launch {
                                listState.animateScrollToItem(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = items[index],
                        style = if (isCentered) {
                            MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                        } else {
                            MaterialTheme.typography.titleMedium
                        },
                        color = if (isCentered) ObsidianOnSurface else ObsidianOnSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.alpha(if (isCentered) 1f else 0.45f)
                    )
                }
            }
        }
    }
}

@Composable
fun TimeFormatSegmentedToggle(
    use24Hour: Boolean,
    label24: String = "24-hour",
    label12: String = "12-hour",
    onSelect24Hour: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(ObsidianSurface.copy(alpha = 0.88f))
            .border(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f), CircleShape)
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SegmentedTabBox(
                label = label24,
                icon = null,
                selected = use24Hour,
                testTag = "time_format_24h_pill",
                onClick = { onSelect24Hour(true) },
                modifier = Modifier.weight(1f)
            )
            SegmentedTabBox(
                label = label12,
                icon = null,
                selected = !use24Hour,
                testTag = "time_format_12h_pill",
                onClick = { onSelect24Hour(false) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun EntryModeSegmentedToggle(
    selectedMode: EntryType,
    strings: LumaStrings,
    onSelectMode: (EntryType) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(ObsidianSurface.copy(alpha = 0.88f))
            .border(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f), CircleShape)
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SegmentedTabBox(
                label = strings.modeSchedule,
                icon = Icons.Filled.Schedule,
                selected = selectedMode == EntryType.SCHEDULE,
                testTag = "mode_pill_schedule",
                onClick = { onSelectMode(EntryType.SCHEDULE) },
                modifier = Modifier.weight(1f)
            )
            SegmentedTabBox(
                label = strings.modeNote,
                icon = Icons.Filled.EditNote,
                selected = selectedMode == EntryType.NOTE,
                testTag = "mode_pill_note",
                onClick = { onSelectMode(EntryType.NOTE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SegmentedTabBox(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier
                        .background(VioletPrimaryContainer)
                        .border(1.dp, VioletOnPrimaryContainer.copy(alpha = 0.25f), CircleShape)
                } else {
                    Modifier.background(Color.Transparent)
                }
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MoveToScheduleDialog(
    card: ScheduleEntity,
    initialDate: LumaDate,
    initialTime: String,
    use24HourFormat: Boolean,
    language: AppLanguage,
    strings: LumaStrings,
    onToggleTimeFormat: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (date: LumaDate, timeText: String) -> Unit
) {
    val today = remember { LumaDate.today() }
    val tomorrow = remember(today) { today.plusDays(1) }
    val nextWeek = remember(today) { today.plusDays(7) }

    var chosenDate by remember(card.id) { mutableStateOf(initialDate) }
    val parts = initialTime.ifBlank { "09:00" }.split(":")
    var hour24 by remember(card.id) {
        mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9)
    }
    var minute by remember(card.id) {
        mutableIntStateOf(parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0)
    }
    var wheelPulse by remember { mutableIntStateOf(0) }
    val canonicalTime = String.format(Locale.US, "%02d:%02d", hour24, minute)
    val shape = RoundedCornerShape(24.dp)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, VioletPrimary.copy(alpha = 0.40f), shape)
                .testTag("move_to_schedule_dialog"),
            shape = shape,
            color = ObsidianSurfaceLow.copy(alpha = 0.97f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.moveToScheduleTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianOnSurface
                        )
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = strings.formatTime(canonicalTime, use24HourFormat),
                        style = LumaMonoTimeStyle,
                        color = VioletPrimary,
                        modifier = Modifier.testTag("move_schedule_live_time")
                    )
                }

                // Compact Date Selector (Quick chips + Day Stepper)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.scheduleDateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianOnSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            strings.todayChip to today,
                            strings.tomorrowChip to tomorrow,
                            strings.nextWeekChip to nextWeek
                        ).forEachIndexed { idx, (label, targetDate) ->
                            val selected = chosenDate == targetDate
                            Surface(
                                onClick = { chosenDate = targetDate },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("move_date_chip_$idx"),
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) VioletPrimaryContainer else ObsidianSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) VioletOnPrimaryContainer.copy(alpha = 0.30f) else ObsidianOutlineVariant.copy(alpha = 0.55f)
                                )
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.50f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { chosenDate = chosenDate.plusDays(-1) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("move_date_prev_btn"),
                                shape = CircleShape,
                                color = Color.Transparent
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = ObsidianOnSurface
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.formatShortDate(chosenDate, language),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = ObsidianOnSurface,
                                    modifier = Modifier.testTag("move_date_display")
                                )
                            }

                            Surface(
                                onClick = { chosenDate = chosenDate.plusDays(1) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("move_date_next_btn"),
                                shape = CircleShape,
                                color = Color.Transparent
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = ObsidianOnSurface
                                    )
                                }
                            }
                        }
                    }
                }

                TimeFormatSegmentedToggle(
                    use24Hour = use24HourFormat,
                    label24 = strings.timeFormat24Option,
                    label12 = strings.timeFormat12Option,
                    onSelect24Hour = onToggleTimeFormat
                )

                // Uniform Vertical Scroll-Wheel Time Picker
                key(use24HourFormat) {
                    if (use24HourFormat) {
                        val hourItems = remember { (0..23).map { String.format(Locale.US, "%02d", it) } }
                        val minuteItems = remember { (0..59).map { String.format(Locale.US, "%02d", it) } }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("move_time_wheel_row_24h"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScrollableWheelColumn(
                                items = hourItems,
                                selectedIndex = hour24,
                                pulseKey = wheelPulse,
                                width = 76.dp,
                                testTag = "move_wheel_hour_24",
                                onSelectedIndexChanged = { hour24 = it }
                            )
                            Text(
                                text = ":",
                                style = MaterialTheme.typography.headlineMedium,
                                color = VioletPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            ScrollableWheelColumn(
                                items = minuteItems,
                                selectedIndex = minute,
                                pulseKey = wheelPulse,
                                width = 76.dp,
                                testTag = "move_wheel_minute",
                                onSelectedIndexChanged = { minute = it }
                            )
                        }
                    } else {
                        val hour12Items = remember { (1..12).map { it.toString() } }
                        val minuteItems = remember { (0..59).map { String.format(Locale.US, "%02d", it) } }
                        val amPmItems = remember { listOf("AM", "PM") }

                        val currentIsPm = hour24 >= 12
                        val currentHour12Index = when {
                            hour24 == 0 -> 11
                            hour24 > 12 -> hour24 - 13
                            else -> hour24 - 1
                        }.coerceIn(0, 11)
                        val currentAmPmIndex = if (currentIsPm) 1 else 0

                        fun updateFrom12Hour(hour12Idx: Int, amPmIdx: Int) {
                            val hour12Value = hour12Idx + 1
                            val isPm = amPmIdx == 1
                            hour24 = when {
                                !isPm && hour12Value == 12 -> 0
                                !isPm -> hour12Value
                                isPm && hour12Value == 12 -> 12
                                else -> hour12Value + 12
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("move_time_wheel_row_12h"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScrollableWheelColumn(
                                items = hour12Items,
                                selectedIndex = currentHour12Index,
                                pulseKey = wheelPulse,
                                width = 66.dp,
                                testTag = "move_wheel_hour_12",
                                onSelectedIndexChanged = { idx ->
                                    updateFrom12Hour(idx, if (hour24 >= 12) 1 else 0)
                                }
                            )
                            Text(
                                text = ":",
                                style = MaterialTheme.typography.headlineMedium,
                                color = VioletPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            ScrollableWheelColumn(
                                items = minuteItems,
                                selectedIndex = minute,
                                pulseKey = wheelPulse,
                                width = 66.dp,
                                testTag = "move_wheel_minute",
                                onSelectedIndexChanged = { minute = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ScrollableWheelColumn(
                                items = amPmItems,
                                selectedIndex = currentAmPmIndex,
                                pulseKey = wheelPulse,
                                width = 64.dp,
                                testTag = "move_wheel_ampm",
                                onSelectedIndexChanged = { idx ->
                                    val h12Idx = when {
                                        hour24 == 0 -> 11
                                        hour24 > 12 -> hour24 - 13
                                        else -> hour24 - 1
                                    }.coerceIn(0, 11)
                                    updateFrom12Hour(h12Idx, idx)
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("move_schedule_cancel_btn")
                    ) {
                        Text(
                            text = strings.cancelBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianOnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(
                        onClick = { onConfirm(chosenDate, canonicalTime) },
                        modifier = Modifier.testTag("move_schedule_confirm_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VioletPrimaryContainer,
                            contentColor = VioletOnPrimaryContainer
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = strings.scheduleBtn,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

