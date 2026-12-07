package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.LumaStrings
import com.example.ui.LumaTab
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianOnSurface
import com.example.ui.theme.ObsidianOnSurfaceVariant
import com.example.ui.theme.ObsidianOutlineVariant
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.ObsidianSurfaceLow
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import com.example.ui.theme.VioletSecondaryContainer

@Composable
fun ObsidianVioletBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = ObsidianBackground)

        // Top-left violet aura bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    VioletPrimaryContainer.copy(alpha = 0.28f),
                    VioletPrimaryContainer.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.12f, size.height * 0.06f),
                radius = size.width * 0.72f
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.12f, size.height * 0.06f)
        )

        // Mid-right secondary violet aura bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    VioletSecondaryContainer.copy(alpha = 0.25f),
                    VioletSecondaryContainer.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.96f, size.height * 0.40f),
                radius = size.width * 0.72f
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.96f, size.height * 0.40f)
        )

        // Bottom-left subtle aura bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    VioletPrimaryContainer.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.30f, size.height * 0.88f),
                radius = size.width * 0.58f
            ),
            radius = size.width * 0.58f,
            center = Offset(size.width * 0.30f, size.height * 0.88f)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    surfaceColor: Color = ObsidianSurfaceLow.copy(alpha = 0.72f),
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (borderColor != null) {
        Brush.verticalGradient(
            colors = listOf(
                borderColor.copy(alpha = 0.60f),
                ObsidianOutlineVariant.copy(alpha = 0.50f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                VioletPrimary.copy(alpha = 0.20f),
                ObsidianOutlineVariant.copy(alpha = 0.50f)
            )
        )
    }
    Surface(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.55f)
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        shape = shape,
        color = surfaceColor,
        contentColor = ObsidianOnSurface
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    contentDescriptionText: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) VioletPrimaryContainer else ObsidianSurfaceHighest,
        animationSpec = tween(150),
        label = "switchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
        animationSpec = tween(150),
        label = "switchThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = tween(150),
        label = "switchOffset"
    )

    Box(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = contentDescriptionText }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) {
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .then(
                    if (!checked) {
                        Modifier.border(1.dp, ObsidianOutlineVariant, CircleShape)
                    } else {
                        Modifier.border(
                            1.dp,
                            VioletOnPrimaryContainer.copy(alpha = 0.25f),
                            CircleShape
                        )
                    }
                )
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

@Composable
fun FloatingGlassBottomDock(
    activeTab: LumaTab,
    strings: LumaStrings,
    hapticsEnabled: Boolean,
    onSelectTab: (LumaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val dockShape = RoundedCornerShape(999.dp)
    val dockBorder = Brush.verticalGradient(
        colors = listOf(
            VioletPrimary.copy(alpha = 0.22f),
            ObsidianOutlineVariant.copy(alpha = 0.60f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 432.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = 0.70f),
                    spotColor = Color.Black.copy(alpha = 0.70f)
                )
                .border(1.dp, dockBorder, dockShape),
            shape = dockShape,
            color = ObsidianSurface.copy(alpha = 0.90f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabItem(
                    label = strings.navNotes,
                    selectedIcon = Icons.Filled.EditNote,
                    unselectedIcon = Icons.Outlined.EditNote,
                    selected = activeTab == LumaTab.CATATAN,
                    testTag = "nav_tab_catatan",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.CATATAN)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = strings.navOverall,
                    selectedIcon = Icons.Filled.StickyNote2,
                    unselectedIcon = Icons.Outlined.StickyNote2,
                    selected = activeTab == LumaTab.OVERALL,
                    testTag = "nav_tab_overall",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.OVERALL)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = strings.navCalendar,
                    selectedIcon = Icons.Filled.CalendarMonth,
                    unselectedIcon = Icons.Outlined.CalendarMonth,
                    selected = activeTab == LumaTab.KALENDER,
                    testTag = "nav_tab_kalender",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.KALENDER)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = strings.navReminder,
                    selectedIcon = Icons.Filled.Bedtime,
                    unselectedIcon = Icons.Outlined.Bedtime,
                    selected = activeTab == LumaTab.PENGINGAT,
                    testTag = "nav_tab_pengingat",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.PENGINGAT)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = strings.navSettings,
                    selectedIcon = Icons.Filled.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    selected = activeTab == LumaTab.SETELAN,
                    testTag = "nav_tab_setelan",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.SETELAN)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(999.dp)
    val bgColor by animateColorAsState(
        targetValue = if (selected) VioletPrimaryContainer else Color.Transparent,
        animationSpec = tween(150),
        label = "dockBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) VioletOnPrimaryContainer else ObsidianOnSurfaceVariant,
        animationSpec = tween(150),
        label = "dockFg"
    )

    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(pillShape)
            .then(
                if (selected) {
                    Modifier
                        .shadow(
                            elevation = 12.dp,
                            shape = pillShape,
                            ambientColor = VioletPrimaryContainer.copy(alpha = 0.55f),
                            spotColor = VioletPrimaryContainer.copy(alpha = 0.55f)
                        )
                        .background(bgColor)
                        .border(
                            1.dp,
                            VioletOnPrimaryContainer.copy(alpha = 0.25f),
                            pillShape
                        )
                } else {
                    Modifier.background(bgColor)
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassHeaderPill(
    onClick: () -> Unit,
    testTag: String,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val pillShape = RoundedCornerShape(999.dp)
    Surface(
        onClick = onClick,
        modifier = modifier
            .testTag(testTag)
            .semantics { contentDescription = contentDescriptionText },
        shape = pillShape,
        color = ObsidianSurfaceLow.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, ObsidianOutlineVariant.copy(alpha = 0.60f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            content()
        }
    }
}
