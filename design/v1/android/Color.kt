package com.orbo.kids.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val OrboYellow = Color(0xFFFFD400)
val OrboInk = Color(0xFF1E1B16)

val ParentLight = lightColorScheme(
    primary = OrboYellow, onPrimary = OrboInk,
    secondaryContainer = Color(0xFFFFE680), onSecondaryContainer = Color(0xFF3D3000),
    tertiaryContainer = Color(0xFFFCE6D6), onTertiaryContainer = Color(0xFF9A3412), // "Serious" flag
    background = Color(0xFFFBF8F1), onBackground = OrboInk,
    surface = Color(0xFFFBF8F1), onSurface = OrboInk, onSurfaceVariant = Color(0xFF5E574A),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainer = Color(0xFFF3EEE2),
    outlineVariant = Color(0xFFE6DFD0), outline = Color(0xFF5E574A),
)

val ParentDark = darkColorScheme(
    primary = OrboYellow, onPrimary = OrboInk,
    secondaryContainer = Color(0xFF4A3F00), onSecondaryContainer = Color(0xFFFFE680),
    tertiaryContainer = Color(0xFF4A2410), onTertiaryContainer = Color(0xFFFFB68A),
    background = Color(0xFF15140F), onBackground = Color(0xFFF3EEE2),
    surface = Color(0xFF15140F), onSurface = Color(0xFFF3EEE2), onSurfaceVariant = Color(0xFFBDB4A2),
    surfaceContainerLowest = Color(0xFF1F1D18), surfaceContainer = Color(0xFF2A2720),
    outlineVariant = Color(0xFF36322A), outline = Color(0xFFBDB4A2),
)

@Immutable
data class OrboExtraColors(
    val success: Color, val avatar: Color, val onAvatar: Color,
    val kidBackground: Color, val kidOnBackground: Color, val kidOnBackgroundVariant: Color,
    val bubble: Color, val onBubble: Color, val holdRing: Color,
    val stepInScrim: Color = Color(0xCC120E00), val askScrim: Color = Color(0x470F0C00),
)

val ExtraLight = OrboExtraColors(Color(0xFF2E6B3A), Color(0xFFFFF1B8), Color(0xFF3D3000),
    Color(0xFFFFF1B8), Color(0xFF2A2100), Color(0xFF5C4A00), Color.White, OrboInk, OrboInk)
val ExtraDark = OrboExtraColors(Color(0xFF8FD19E), Color(0xFFFFF1B8), Color(0xFF3D3000),
    Color(0xFF1B1A2E), Color(0xFFFFF6CC), Color(0xFFD9D2AE), Color.White, OrboInk, OrboYellow)

val LocalOrboColors = staticCompositionLocalOf { ExtraLight }
