package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.notifications.ReminderScheduler
import com.example.ui.LumaStrings
import com.example.ui.LumaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderPill
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachPriority
import com.example.ui.theme.ReminderAmberAccent
import com.example.ui.theme.ReminderAmberGlow
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import com.example.ui.theme.VioletSecondaryContainer

@Composable
fun PengingatScreen(
    state: LumaUiState,
    strings: LumaStrings,
    onBackToNotes: () -> Unit,
    onToggleNightReminder: (Boolean) -> Unit,
    onSelectNightTime: (String) -> Unit,
    onSetNightCustomText: (String) -> Unit,
    onToggleTimeFormat: (Boolean) -> Unit,
    onToggleDayOfReminder: (Boolean) -> Unit,
    onSelectLeadMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = state.settings.soundHapticsEnabled
    var showNightTimePicker by remember { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var canScheduleExact by remember {
        mutableStateOf(ReminderScheduler.canScheduleExact(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                canScheduleExact = ReminderScheduler.canScheduleExact(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasNotificationPermission = granted
        }
    )

    fun ensureNotificationPermissionIfEnabling(enabling: Boolean) {
        if (enabling && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            hasNotificationPermission = granted
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (showNightTimePicker) {
        GlassTimePickerDialog(
            initialTime = state.settings.nightReminderTime,
            use24HourFormat = state.settings.use24HourFormat,
            strings = strings,
            onToggleTimeFormat = onToggleTimeFormat,
            onDismiss = { showNightTimePicker = false },
            onTimeSelected = { chosen ->
                onSelectNightTime(chosen)
                showNightTimePicker = false
            }
        )
    }

    val agendaCount = state.tomorrowSchedules.size
    val customText = state.settings.nightReminderCustomText.trim()
    val agendaSummary = state.tomorrowSchedules
        .sortedByDescending { it.isPriority }
        .take(3)
        .joinToString(" · ") { item ->
            val star = if (item.isPriority) "★ " else ""
            val timeDisplay = strings.formatTime(item.timeText, state.settings.use24HourFormat)
            "$star$timeDisplay ${item.title}"
        }

    val nightPreviewBody = when {
        !state.settings.nightReminderEnabled -> strings.disabledLabel
        customText.isNotEmpty() && agendaSummary.isNotEmpty() -> "$customText\n$agendaSummary"
        customText.isNotEmpty() -> customText
        state.tomorrowSchedules.isEmpty() -> strings.noTomorrowAgenda
        else -> agendaSummary
    }

    val nextPriority = state.nextPrioritySchedule

    Box(
        modifier = modifier.fillMaxSize(),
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
            // Distinct Warm Amber/Rose Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .background(ReminderAmberGlow.copy(alpha = 0.25f))
                            .border(1.dp, ReminderAmberAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = null,
                            tint = ReminderAmberAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.reminderSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = ReminderAmberAccent
                        )
                        Text(
                            text = strings.reminderTitle,
                            style = MaterialTheme.typography.displayLarge,
                            color = ObsidianOnSurface
                        )
                    }
                }

                GlassHeaderPill(
                    onClick = onBackToNotes,
                    testTag = "reminder_agenda_badge",
                    contentDescriptionText = stringResource(R.string.cd_back_to_notes)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EditNote,
                        contentDescription = null,
                        tint = ReminderAmberAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$agendaCount ${strings.agendaBadgeSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianOnSurface
                    )
                }
            }

            // Permission Banner when OS notification permission is denied on Android 13+
            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notif_permission_banner"),
                    cornerRadius = 20.dp,
                    borderColor = ReminderAmberAccent.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = ReminderAmberAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.notifPermissionBanner,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            modifier = Modifier.testTag("notif_permission_allow_btn"),
                            shape = RoundedCornerShape(999.dp),
                            color = ReminderAmberGlow
                        ) {
                            Text(
                                text = strings.notifAllowBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Exact Alarm Banner on Android 12+ if exact scheduling was revoked
            if (!canScheduleExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exact_alarm_banner"),
                    cornerRadius = 20.dp,
                    borderColor = ReminderAmberAccent.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Alarm,
                            contentDescription = null,
                            tint = ReminderAmberAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.exactAlarmBanner,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianOnSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.fromParts("package", context.packageName, null)
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.testTag("exact_alarm_allow_btn"),
                            shape = RoundedCornerShape(999.dp),
                            color = ReminderAmberGlow
                        ) {
                            Text(
                                text = strings.exactAlarmBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Section 1: Notif Malam (H-1)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = ReminderAmberAccent.copy(alpha = 0.28f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ReminderAmberGlow.copy(alpha = 0.25f))
                                    .border(1.dp, ReminderAmberAccent.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bedtime,
                                    contentDescription = null,
                                    tint = ReminderAmberAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = strings.nightNotifTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ObsidianOnSurface
                                )
                                Text(
                                    text = strings.nightNotifDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianOnSurfaceVariant
                                )
                            }
                        }

                        LiquidGlassSwitch(
                            checked = state.settings.nightReminderEnabled,
                            onCheckedChange = { next ->
                                ensureNotificationPermissionIfEnabling(next)
                                onToggleNightReminder(next)
                            },
                            hapticsEnabled = hapticsEnabled,
                            contentDescriptionText = strings.nightNotifTitle,
                            testTag = "night_reminder_switch"
                        )
                    }

                    // 3 Quick Time Chips + Uniform Scroll-Wheel Custom Time Picker
                    val isPresetTime = state.settings.nightReminderTime in listOf("20:00", "21:00", "22:00")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("20:00", "21:00", "22:00").forEach { timeOption ->
                            val selected = state.settings.nightReminderTime == timeOption
                            ReminderChoicePill(
                                text = strings.formatTime(timeOption, state.settings.use24HourFormat),
                                selected = selected,
                                testTag = "night_time_chip_${timeOption.replace(":", "")}",
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectNightTime(timeOption)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showNightTimePicker = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("night_custom_time_btn"),
                        shape = RoundedCornerShape(999.dp),
                        color = if (!isPresetTime) VioletPrimaryContainer else ObsidianSurface.copy(alpha = 0.82f),
                        border = BorderStroke(
                            1.dp,
                            if (!isPresetTime) VioletOnPrimaryContainer.copy(alpha = 0.30f) else ReminderAmberAccent.copy(alpha = 0.40f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = if (!isPresetTime) VioletOnPrimaryContainer else ReminderAmberAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "  ${strings.customTimeBtn} · ${strings.formatTime(state.settings.nightReminderTime, state.settings.use24HourFormat)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!isPresetTime) VioletOnPrimaryContainer else ObsidianOnSurface
                            )
                        }
                    }

                    // Customizable Night Alert Message Input + Quick Reset
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.nightCustomMsgLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianOnSurfaceVariant
                            )
                            if (state.settings.nightReminderCustomText.isNotBlank()) {
                                Surface(
                                    onClick = { onSetNightCustomText("") },
                                    modifier = Modifier.testTag("night_custom_message_reset_btn"),
                                    shape = RoundedCornerShape(999.dp),
                                    color = ObsidianSurface.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RestartAlt,
                                            contentDescription = null,
                                            tint = ReminderAmberAccent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = strings.resetBtn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ReminderAmberAccent
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.55f))
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                if (state.settings.nightReminderCustomText.isEmpty()) {
                                    Text(
                                        text = strings.nightCustomMsgPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ObsidianOnSurfaceVariant.copy(alpha = 0.55f)
                                    )
                                }
                                BasicTextField(
                                    value = state.settings.nightReminderCustomText,
                                    onValueChange = onSetNightCustomText,
                                    minLines = 1,
                                    maxLines = 3,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianOnSurface),
                                    cursorBrush = SolidColor(ReminderAmberAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("night_custom_message_input")
                                )
                            }
                        }
                    }

                    // Live Notification Preview Box
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (state.settings.nightReminderEnabled) 1f else 0.55f)
                            .testTag("night_preview_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = ObsidianSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.40f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = ReminderAmberAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (state.settings.nightReminderEnabled) {
                                            "${strings.tomorrowLabel} · $agendaCount ${strings.agendaBadgeSuffix}"
                                        } else {
                                            "${strings.tomorrowLabel} · ${strings.disabledLabel}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ReminderAmberAccent
                                    )
                                    Text(
                                        text = strings.formatTime(state.settings.nightReminderTime, state.settings.use24HourFormat),
                                        style = LumaMonoTimeStyle,
                                        color = ReminderAmberAccent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showNightTimePicker = true }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("night_preview_time")
                                    )
                                }
                                Text(
                                    text = nightPreviewBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianOnSurface,
                                    modifier = Modifier.testTag("night_preview_body")
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Notif Hari H (Sebelum Acara / Tepat Waktu)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = PeachPriority.copy(alpha = 0.28f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PeachContainer.copy(alpha = 0.30f))
                                    .border(1.dp, PeachPriority.copy(alpha = 0.30f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Alarm,
                                    contentDescription = null,
                                    tint = PeachPriority,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = strings.dayOfNotifTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ObsidianOnSurface
                                )
                                Text(
                                    text = strings.dayOfNotifDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ObsidianOnSurfaceVariant
                                )
                            }
                        }

                        LiquidGlassSwitch(
                            checked = state.settings.dayOfReminderEnabled,
                            onCheckedChange = { next ->
                                ensureNotificationPermissionIfEnabling(next)
                                onToggleDayOfReminder(next)
                            },
                            hapticsEnabled = hapticsEnabled,
                            contentDescriptionText = strings.dayOfNotifTitle,
                            testTag = "dayof_reminder_switch"
                        )
                    }

                    // 4 Lead Chips: On time (0m), -15m, -30m, -1h
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0, 15, 30, 60).forEach { minutes ->
                            val selected = state.settings.dayOfLeadMinutes == minutes
                            ReminderChoicePill(
                                text = strings.formatLeadChip(minutes),
                                selected = selected,
                                testTag = "dayof_lead_chip_$minutes",
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectLeadMinutes(minutes)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Luminous Gradient Priority Preview Card
                    val previewShape = RoundedCornerShape(20.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (state.settings.dayOfReminderEnabled) 1f else 0.55f)
                            .testTag("dayof_preview_card")
                            .shadow(
                                elevation = 14.dp,
                                shape = previewShape,
                                ambientColor = VioletPrimaryContainer.copy(alpha = 0.45f),
                                spotColor = VioletPrimaryContainer.copy(alpha = 0.45f)
                            )
                            .clip(previewShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        VioletPrimaryContainer.copy(alpha = 0.88f),
                                        VioletSecondaryContainer.copy(alpha = 0.88f)
                                    )
                                )
                            )
                            .border(1.dp, VioletPrimary.copy(alpha = 0.30f), previewShape)
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = PeachPriority,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (state.settings.dayOfReminderEnabled) {
                                            strings.formatLeadLabel(state.settings.dayOfLeadMinutes)
                                        } else {
                                            strings.disabledLabel
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VioletOnPrimaryContainer,
                                        modifier = Modifier.testTag("dayof_preview_label")
                                    )
                                    Text(
                                        text = nextPriority?.let {
                                            strings.formatTime(it.timeText, state.settings.use24HourFormat)
                                        } ?: "--:--",
                                        style = LumaMonoTimeStyle,
                                        color = VioletOnPrimaryContainer
                                    )
                                }
                                Text(
                                    text = nextPriority?.title ?: strings.noPrioritySchedule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VioletOnPrimaryContainer,
                                    modifier = Modifier.testTag("dayof_preview_title")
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
private fun ReminderChoicePill(
    text: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(999.dp)
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = shape,
        color = if (selected) ReminderAmberGlow else ObsidianSurface.copy(alpha = 0.82f),
        border = if (selected) {
            BorderStroke(1.dp, ReminderAmberAccent.copy(alpha = 0.45f))
        } else {
            BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
        },
        shadowElevation = if (selected) 8.dp else 0.dp
    ) {
        Text(
            text = text,
            style = LumaMonoTimeStyle,
            color = if (selected) Color.White else ObsidianOnSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        )
    }
}
