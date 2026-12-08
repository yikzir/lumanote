package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ExportFormat
import com.example.ui.LumaStrings
import com.example.ui.LumaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.components.LumaBrandIcon
import com.example.ui.theme.LumaMonoTimeStyle
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SettingsTealAccent
import com.example.ui.theme.SettingsTealGlow
import com.example.ui.theme.VioletPrimary

@Composable
fun SetelanScreen(
    state: LumaUiState,
    strings: LumaStrings,
    onEditName: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenReminder: () -> Unit,
    onToggleCalendarSync: (Boolean) -> Unit,
    onToggleSoundHaptics: (Boolean) -> Unit,
    onSelectExportFormat: (ExportFormat) -> Unit,
    onSelectTimeFormat: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = state.settings.soundHapticsEnabled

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
            // Distinct Cool Teal Top Header with Settings Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SettingsTealGlow.copy(alpha = 0.25f))
                            .border(1.dp, SettingsTealAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${strings.settingsBrand} · ${strings.settingsSubtitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SettingsTealAccent
                        )
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.displayLarge,
                            color = ObsidianOnSurface,
                            modifier = Modifier.testTag("settings_title")
                        )
                    }
                }

                LumaBrandIcon(size = 38.dp, cornerRadius = 11.dp)
            }

            // Card 1: Bahasa (Language) — Primary Setting
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = SettingsTealAccent.copy(alpha = 0.24f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.languageLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianOnSurface,
                            modifier = Modifier.testTag("settings_language_label")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguagePillButton(
                            label = "Indonesia",
                            selected = state.settings.language == AppLanguage.ID,
                            testTag = "lang_pill_id",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectLanguage(AppLanguage.ID)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LanguagePillButton(
                            label = "English",
                            selected = state.settings.language == AppLanguage.EN,
                            testTag = "lang_pill_en",
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectLanguage(AppLanguage.EN)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Card 2: Umum & Notifikasi
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = SettingsTealAccent.copy(alpha = 0.24f),
                contentPadding = PaddingValues(0.dp)
            ) {
                // Display Name Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_name_row")
                        .clickable(onClick = onEditName)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.profileNameSetting,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.settings.userName.ifBlank { strings.profileNameEmpty },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.settings.userName.isNotBlank()) SettingsTealAccent else ObsidianOnSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = stringResource(R.string.cd_chevron_right),
                            tint = ObsidianOnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                )

                // Link to Night Reminder
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_notif_row")
                        .clickable(onClick = onOpenReminder)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.notifAndReminder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.settings.nightReminderEnabled) {
                                strings.formatTime(state.settings.nightReminderTime, state.settings.use24HourFormat)
                            } else {
                                strings.disabledLabel
                            },
                            style = LumaMonoTimeStyle,
                            color = ObsidianOnSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = stringResource(R.string.cd_chevron_right),
                            tint = ObsidianOnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                )

                // Google Calendar Sync Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.calendarSyncSetting,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                    }
                    LiquidGlassSwitch(
                        checked = state.settings.calendarSyncEnabled,
                        onCheckedChange = onToggleCalendarSync,
                        hapticsEnabled = hapticsEnabled,
                        contentDescriptionText = strings.calendarSyncSetting,
                        testTag = "settings_calendar_sync_switch"
                    )
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                )

                // Sound & Haptic Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.soundAndHaptics,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                    }
                    LiquidGlassSwitch(
                        checked = state.settings.soundHapticsEnabled,
                        onCheckedChange = onToggleSoundHaptics,
                        hapticsEnabled = hapticsEnabled,
                        contentDescriptionText = strings.soundAndHaptics,
                        testTag = "settings_sound_haptics_switch"
                    )
                }
            }

            // Card 3: Tampilan Jam & Ekspor
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = SettingsTealAccent.copy(alpha = 0.24f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.timeFormatLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                    }

                    TimeFormatSegmentedToggle(
                        use24Hour = state.settings.use24HourFormat,
                        label24 = strings.timeFormat24Option,
                        label12 = strings.timeFormat12Option,
                        onSelect24Hour = { use24 ->
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTimeFormat(use24)
                        }
                    )

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = ObsidianOutlineVariant.copy(alpha = 0.30f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.IosShare,
                            contentDescription = null,
                            tint = SettingsTealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.defaultShareFormat,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ObsidianOnSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExportFormat.entries.forEach { format ->
                            val selected = state.settings.defaultExportFormat == format
                            val shape = RoundedCornerShape(999.dp)
                            Surface(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectExportFormat(format)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_format_pill_${format.extension}"),
                                shape = shape,
                                color = if (selected) SettingsTealGlow else ObsidianSurface.copy(alpha = 0.82f),
                                border = if (selected) {
                                    BorderStroke(1.dp, SettingsTealAccent.copy(alpha = 0.45f))
                                } else {
                                    BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
                                },
                                shadowElevation = if (selected) 8.dp else 0.dp
                            ) {
                                Text(
                                    text = ".${format.extension}",
                                    style = LumaMonoTimeStyle,
                                    color = if (selected) Color.White else ObsidianOnSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Footer: App Branding & Version
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LumaBrandIcon(size = 24.dp, cornerRadius = 7.dp)
                    Text(
                        text = "${strings.settingsBrand} · ${strings.appVersionLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianOnSurfaceVariant
                    )
                }
                Text(
                    text = "v1.0.0",
                    style = LumaMonoTimeStyle,
                    color = VioletPrimary
                )
            }
        }
    }
}

@Composable
private fun LanguagePillButton(
    label: String,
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
        color = if (selected) SettingsTealGlow else ObsidianSurface.copy(alpha = 0.82f),
        border = if (selected) {
            BorderStroke(1.dp, SettingsTealAccent.copy(alpha = 0.45f))
        } else {
            BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
        },
        shadowElevation = if (selected) 8.dp else 0.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else ObsidianOnSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        )
    }
}
