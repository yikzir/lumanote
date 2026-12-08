package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.example.ui.theme.ReminderAmberAccent
import com.example.ui.theme.ReminderAmberGlow
import com.example.ui.theme.ReminderRoseGlow
import com.example.ui.theme.ScheduleBlueDeep
import com.example.ui.theme.ScheduleBlueGlow
import com.example.ui.theme.ScheduleCyanAccent
import com.example.ui.theme.SettingsTealAccent
import com.example.ui.theme.SettingsTealGlow
import com.example.ui.theme.VioletOnPrimaryContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryContainer
import com.example.ui.theme.VioletSecondaryContainer

@Composable
fun ObsidianVioletBackdrop(
    activeTab: LumaTab = LumaTab.OVERALL,
    modifier: Modifier = Modifier
) {
    val targetTopGlow = when (activeTab) {
        LumaTab.OVERALL -> VioletPrimaryContainer
        LumaTab.SCHEDULE -> ScheduleBlueGlow
        LumaTab.PENGINGAT -> ReminderAmberGlow
        LumaTab.SETELAN -> SettingsTealGlow
    }
    val targetSideGlow = when (activeTab) {
        LumaTab.OVERALL -> VioletSecondaryContainer
        LumaTab.SCHEDULE -> ScheduleBlueDeep
        LumaTab.PENGINGAT -> ReminderRoseGlow
        LumaTab.SETELAN -> VioletSecondaryContainer
    }
    val topGlow by animateColorAsState(
        targetValue = targetTopGlow,
        animationSpec = tween(360),
        label = "topAmbientGlow"
    )
    val sideGlow by animateColorAsState(
        targetValue = targetSideGlow,
        animationSpec = tween(360),
        label = "sideAmbientGlow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = ObsidianBackground)

        // Top-left ambient section tint bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    topGlow.copy(alpha = 0.28f),
                    topGlow.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.14f, size.height * 0.05f),
                radius = size.width * 0.74f
            ),
            radius = size.width * 0.74f,
            center = Offset(size.width * 0.14f, size.height * 0.05f)
        )

        // Mid-right secondary ambient bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    sideGlow.copy(alpha = 0.22f),
                    sideGlow.copy(alpha = 0.07f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.96f, size.height * 0.38f),
                radius = size.width * 0.72f
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.96f, size.height * 0.38f)
        )

        // Bottom-left subtle aura bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    topGlow.copy(alpha = 0.14f),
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
    val activeAccent = when (activeTab) {
        LumaTab.OVERALL -> VioletPrimary
        LumaTab.SCHEDULE -> ScheduleCyanAccent
        LumaTab.PENGINGAT -> ReminderAmberAccent
        LumaTab.SETELAN -> SettingsTealAccent
    }
    val dockBorder = Brush.verticalGradient(
        colors = listOf(
            activeAccent.copy(alpha = 0.28f),
            ObsidianOutlineVariant.copy(alpha = 0.60f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = 0.72f),
                    spotColor = Color.Black.copy(alpha = 0.72f)
                )
                .border(1.dp, dockBorder, dockShape),
            shape = dockShape,
            color = ObsidianSurface.copy(alpha = 0.92f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabItem(
                    contentDesc = strings.navOverall,
                    selectedIcon = Icons.Filled.StickyNote2,
                    unselectedIcon = Icons.Outlined.StickyNote2,
                    selected = activeTab == LumaTab.OVERALL,
                    activeContainer = VioletPrimaryContainer,
                    activeGlowColor = VioletPrimary,
                    testTag = "nav_tab_overall",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.OVERALL)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    contentDesc = strings.navSchedule,
                    selectedIcon = Icons.Filled.CalendarMonth,
                    unselectedIcon = Icons.Outlined.CalendarMonth,
                    selected = activeTab == LumaTab.SCHEDULE,
                    activeContainer = ScheduleBlueGlow,
                    activeGlowColor = ScheduleCyanAccent,
                    testTag = "nav_tab_schedule",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.SCHEDULE)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    contentDesc = strings.navReminder,
                    selectedIcon = Icons.Filled.Bedtime,
                    unselectedIcon = Icons.Outlined.Bedtime,
                    selected = activeTab == LumaTab.PENGINGAT,
                    activeContainer = ReminderAmberGlow,
                    activeGlowColor = ReminderAmberAccent,
                    testTag = "nav_tab_pengingat",
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab(LumaTab.PENGINGAT)
                    },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    contentDesc = strings.navSettings,
                    selectedIcon = Icons.Filled.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    selected = activeTab == LumaTab.SETELAN,
                    activeContainer = SettingsTealGlow,
                    activeGlowColor = SettingsTealAccent,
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
    contentDesc: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    activeContainer: Color,
    activeGlowColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(999.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "dockPressScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) activeContainer.copy(alpha = 0.88f) else Color.Transparent,
        animationSpec = tween(200),
        label = "dockBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else ObsidianOnSurfaceVariant,
        animationSpec = tween(200),
        label = "dockFg"
    )
    val indicatorWidth by animateDpAsState(
        targetValue = if (selected) 18.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium),
        label = "dockDotWidth"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
            .clip(pillShape)
            .then(
                if (selected) {
                    Modifier
                        .shadow(
                            elevation = 14.dp,
                            shape = pillShape,
                            ambientColor = activeGlowColor.copy(alpha = 0.55f),
                            spotColor = activeGlowColor.copy(alpha = 0.55f)
                        )
                        .background(bgColor)
                        .border(
                            1.dp,
                            activeGlowColor.copy(alpha = 0.42f),
                            pillShape
                        )
                } else {
                    Modifier.background(bgColor)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = contentDesc,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            if (indicatorWidth > 0.dp) {
                Box(
                    modifier = Modifier
                        .width(indicatorWidth)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(activeGlowColor)
                )
            }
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "pillPressScale"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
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
