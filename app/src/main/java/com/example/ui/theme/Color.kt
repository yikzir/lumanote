package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Strict 3-Color Unified Obsidian & Violet Liquid Glass Palette
// 1. Base Background: Deep Obsidian Dark (#0D0B14)
val ObsidianBackground = Color(0xFF0D0B14)
val ObsidianSurfaceLowest = Color(0xFF09070F)
val ObsidianSurfaceLow = Color(0xFF14111D)
val ObsidianSurface = Color(0xFF181523)
val ObsidianSurfaceHigh = Color(0xFF211D2F)
val ObsidianSurfaceHighest = Color(0xFF2B263C)
val ObsidianSurfaceBright = Color(0xFF332D46)

// 2. Surface / Cards: Translucent Dark Liquid Glass (rgba(255,255,255,0.05) + 1px rgba(255,255,255,0.08) border)
val GlassCardSurface = Color(0x0DFFFFFF)
val GlassCardBorder = Color(0x14FFFFFF)

// 3. Single Primary Accent: Soft Luminous Violet (#7C5CFF)
val VioletPrimary = Color(0xFF7C5CFF)
val VioletOnPrimary = Color(0xFFFFFFFF)
val VioletPrimaryContainer = Color(0xFF7C5CFF)
val VioletOnPrimaryContainer = Color(0xFFFFFFFF)

val VioletSecondary = Color(0xFFB39DFF)
val VioletOnSecondary = Color(0xFF1E1047)
val VioletSecondaryContainer = Color(0xFF31245E)
val VioletOnSecondaryContainer = Color(0xFFE9E2FF)

// Neutral Priority & Text Tokens (no multi-color neon clutter)
val PeachPriority = Color(0xFFB8A9FF)
val PeachOnPriority = Color(0xFF1E1047)
val PeachContainer = Color(0xFF2B234D)
val PeachOnContainer = Color(0xFFEDE8FF)

val ObsidianOnSurface = Color(0xFFF3F0FA)
val ObsidianOnSurfaceVariant = Color(0xFFB6AFC8)
val ObsidianOutline = Color(0xFF7E7792)
val ObsidianOutlineVariant = Color(0x2EFFFFFF)

val ErrorRed = Color(0xFFFF8A8A)
val OnErrorRed = Color(0xFF4F0005)
val ErrorContainer = Color(0xFF6B161E)
val OnErrorContainer = Color(0xFFFFDAD6)

data class NoteCardPalette(
    val surface: Color,
    val accentBorder: Color,
    val swatch: Color
)

fun noteCardPalette(color: com.example.data.NoteCardColor): NoteCardPalette = when (color) {
    com.example.data.NoteCardColor.DEFAULT -> NoteCardPalette(
        surface = GlassCardSurface,
        accentBorder = GlassCardBorder,
        swatch = Color(0xFF1D1A29)
    )
    com.example.data.NoteCardColor.VIOLET -> NoteCardPalette(
        surface = Color(0xFF1F1836),
        accentBorder = VioletPrimary.copy(alpha = 0.42f),
        swatch = Color(0xFF7C5CFF)
    )
    com.example.data.NoteCardColor.PEACH -> NoteCardPalette(
        surface = Color(0xFF281B24),
        accentBorder = Color(0x40FFFFFF),
        swatch = Color(0xFF9F5B50)
    )
    com.example.data.NoteCardColor.TEAL -> NoteCardPalette(
        surface = Color(0xFF142429),
        accentBorder = Color(0x40FFFFFF),
        swatch = Color(0xFF2C7A7B)
    )
    com.example.data.NoteCardColor.BLUE -> NoteCardPalette(
        surface = Color(0xFF161F33),
        accentBorder = Color(0x40FFFFFF),
        swatch = Color(0xFF3B5CA8)
    )
    com.example.data.NoteCardColor.ROSE -> NoteCardPalette(
        surface = Color(0xFF261726),
        accentBorder = Color(0x40FFFFFF),
        swatch = Color(0xFF9A3E72)
    )
    com.example.data.NoteCardColor.SLATE -> NoteCardPalette(
        surface = Color(0xFF1B1F2A),
        accentBorder = Color(0x40FFFFFF),
        swatch = Color(0xFF475569)
    )
}
