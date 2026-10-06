// Adapted from design/v1/android/Color.kt (approved Round 1, ADR-008). Values are the design team's; only the
// package changed. Orbo yellow #FFD400 is fixed by the spec (U5).
package com.orbo.shared.theme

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

/** Colors Material 3 has no role for: success, avatar, the kid side, bubbles and scrims. */
@Immutable
data class OrboExtraColors(
    val success: Color, val avatar: Color, val onAvatar: Color,
    val kidBackground: Color, val kidOnBackground: Color, val kidOnBackgroundVariant: Color,
    val bubble: Color, val onBubble: Color, val holdRing: Color,
    val stepInScrim: Color = Color(0xCC120E00), val askScrim: Color = Color(0x470F0C00),
)

val ExtraLight = OrboExtraColors(
    success = Color(0xFF2E6B3A), avatar = Color(0xFFFFF1B8), onAvatar = Color(0xFF3D3000),
    kidBackground = Color(0xFFFFF1B8), kidOnBackground = Color(0xFF2A2100), kidOnBackgroundVariant = Color(0xFF5C4A00),
    bubble = Color.White, onBubble = OrboInk, holdRing = OrboInk,
)
val ExtraDark = OrboExtraColors(
    success = Color(0xFF8FD19E), avatar = Color(0xFFFFF1B8), onAvatar = Color(0xFF3D3000),
    kidBackground = Color(0xFF1B1A2E), kidOnBackground = Color(0xFFFFF6CC), kidOnBackgroundVariant = Color(0xFFD9D2AE),
    bubble = Color.White, onBubble = OrboInk, holdRing = OrboYellow,
)

val LocalOrboColors = staticCompositionLocalOf { ExtraLight }
