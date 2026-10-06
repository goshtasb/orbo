// Adapted from design/v1/android/Dimens.kt (approved Round 1, ADR-008). Spacing, radius, sizes and motion timings.
package com.orbo.shared.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object Space {
    val x4 = 4.dp; val x6 = 6.dp; val x8 = 8.dp; val x10 = 10.dp; val x12 = 12.dp; val x14 = 14.dp
    val x16 = 16.dp; val x20 = 20.dp; val x24 = 24.dp; val x28 = 28.dp; val x32 = 32.dp; val x40 = 40.dp
}

object Radius {
    val badge = 13.dp; val barTrack = 3.dp; val appIconSmall = 10.dp; val tileIcon = 12.dp; val row = 14.dp
    val card = 20.dp; val cardLarge = 24.dp; val kidAppIcon = 28.dp; val bubble = 22.dp; val sheet = 28.dp
}

object Size {
    val touchMin = 48.dp; val primaryButton = 56.dp; val okButton = 64.dp; val okButtonMinWidth = 160.dp
    val kidAppIcon = 88.dp; val orboFloating = 64.dp; val orboStepIn = 180.dp; val orboAppBar = 30.dp
    val avatar = 48.dp; val countdownDisc = 112.dp; val holdRingBox = 80.dp; val holdRingStroke = 5.dp
    val edgeInset = 12.dp; val captionMaxWidth = 232.dp; val stepCaptionMaxWidth = 296.dp
}

val OrboShapes = Shapes(
    small = RoundedCornerShape(Radius.row), medium = RoundedCornerShape(Radius.card),
    large = RoundedCornerShape(Radius.cardLarge), extraLarge = RoundedCornerShape(Radius.sheet),
)

/** Screen-level timings from design/v1/tokens/tokens.json "motion". Step-in auto-return = TTS length + extra. */
object Motion {
    const val COUNTDOWN_STEP_MS = 900L
    const val GREETING_MS = 2600L
    const val HOLD_TO_HEAR_MS = 450L
    const val HOLD_TO_EXIT_MS = 2000L
    const val DRAG_SLOP_DP = 8
    const val LISTEN_MAX_MS = 15_000L
    const val NUDGE_VISIBLE_MS = 5000L
    const val STEP_IN_EXTRA_AFTER_TTS_MS = 1000L
    const val STEP_IN_SCRIM_FADE_MS = 400
}
