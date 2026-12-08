package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// LumaNote Dark Obsidian-Violet Liquid Glass Tokens
val ObsidianBackground = Color(0xFF14121D)
val ObsidianSurfaceLowest = Color(0xFF0F0D18)
val ObsidianSurfaceLow = Color(0xFF1C1A25)
val ObsidianSurface = Color(0xFF201E2A)
val ObsidianSurfaceHigh = Color(0xFF2B2834)
val ObsidianSurfaceHighest = Color(0xFF36333F)
val ObsidianSurfaceBright = Color(0xFF3A3744)

val VioletPrimary = Color(0xFFCCBDFF)
val VioletOnPrimary = Color(0xFF360096)
val VioletPrimaryContainer = Color(0xFF7048E8)
val VioletOnPrimaryContainer = Color(0xFFEDE4FF)

val VioletSecondary = Color(0xFFCCBDFF)
val VioletOnSecondary = Color(0xFF342468)
val VioletSecondaryContainer = Color(0xFF4D3E82)
val VioletOnSecondaryContainer = Color(0xFFBFAEFB)

val PeachPriority = Color(0xFFFFB599)
val PeachOnPriority = Color(0xFF5A1C00)
val PeachContainer = Color(0xFFB84100)
val PeachOnContainer = Color(0xFFFFE3DA)

val ObsidianOnSurface = Color(0xFFE6E0F0)
val ObsidianOnSurfaceVariant = Color(0xFFCAC3D7)
val ObsidianOutline = Color(0xFF948EA1)
val ObsidianOutlineVariant = Color(0xFF494455)

val ErrorRed = Color(0xFFFFB4AB)
val OnErrorRed = Color(0xFF690005)
val ErrorContainer = Color(0xFF93000A)
val OnErrorContainer = Color(0xFFFFDAD6)

val SuccessGreen = Color(0xFF4ADE80)
val OnSuccessGreen = Color(0xFF052E16)

// Distinct Section Ambient Glow & Header Accent Tokens
val ScheduleCyanAccent = Color(0xFF67E8F9)
val ScheduleBlueGlow = Color(0xFF0284C7)
val ScheduleBlueDeep = Color(0xFF1E3A8A)

val ReminderAmberAccent = Color(0xFFFDBA74)
val ReminderAmberGlow = Color(0xFFD97706)
val ReminderRoseGlow = Color(0xFFBE185D)

val SettingsTealAccent = Color(0xFF5EEAD4)
val SettingsTealGlow = Color(0xFF0F766E)

data class NoteCardPalette(
    val surface: Color,
    val accentBorder: Color,
    val swatch: Color
)

fun noteCardPalette(color: com.example.data.NoteCardColor): NoteCardPalette = when (color) {
    com.example.data.NoteCardColor.DEFAULT -> NoteCardPalette(
        surface = ObsidianSurfaceLow,
        accentBorder = VioletPrimary.copy(alpha = 0.22f),
        swatch = Color(0xFF282534)
    )
    com.example.data.NoteCardColor.VIOLET -> NoteCardPalette(
        surface = Color(0xFF261E40),
        accentBorder = Color(0xFF9F7AEA),
        swatch = Color(0xFF6B46C1)
    )
    com.example.data.NoteCardColor.PEACH -> NoteCardPalette(
        surface = Color(0xFF332122),
        accentBorder = Color(0xFFFFB599),
        swatch = Color(0xFFB85D3B)
    )
    com.example.data.NoteCardColor.TEAL -> NoteCardPalette(
        surface = Color(0xFF172B2E),
        accentBorder = Color(0xFF5EEAD4),
        swatch = Color(0xFF0D9488)
    )
    com.example.data.NoteCardColor.BLUE -> NoteCardPalette(
        surface = Color(0xFF1B253B),
        accentBorder = Color(0xFF7AA2F7),
        swatch = Color(0xFF3B66C4)
    )
    com.example.data.NoteCardColor.ROSE -> NoteCardPalette(
        surface = Color(0xFF311C2D),
        accentBorder = Color(0xFFF472B6),
        swatch = Color(0xFFBE3E82)
    )
    com.example.data.NoteCardColor.SLATE -> NoteCardPalette(
        surface = Color(0xFF232732),
        accentBorder = Color(0xFF94A3B8),
        swatch = Color(0xFF475569)
    )
}
