// Adapted from design/v1/android/Theme.kt (approved Round 1, ADR-008).
package com.orbo.shared.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun OrboTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // No dynamic color: Orbo's yellow and the flag colors must stay fixed.
    CompositionLocalProvider(LocalOrboColors provides if (dark) ExtraDark else ExtraLight) {
        MaterialTheme(
            colorScheme = if (dark) ParentDark else ParentLight,
            typography = ParentTypography,
            shapes = OrboShapes,
            content = content,
        )
    }
}

object OrboThemeExt {
    val colors: OrboExtraColors @Composable get() = LocalOrboColors.current
}
