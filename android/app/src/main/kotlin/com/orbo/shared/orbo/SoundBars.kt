package com.orbo.shared.orbo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** Speaking indicator for pre-readers: 4–5 ink bars, scaleY 0.35 ↔ 1, ~850 ms, staggered (motion spec "soundBars"). */
@Composable
fun SoundBars(
    modifier: Modifier = Modifier,
    color: Color = OrboInkColor,
    bars: Int = 4,
    width: Dp = 24.dp,
    height: Dp = 16.dp,
    reduceMotion: Boolean = rememberReduceMotion(),
) {
    val t by rememberInfiniteTransition(label = "bars").animateFloat(0f, 1f, infiniteRepeatable(tween(850, easing = LinearEasing)), label = "t")
    Canvas(modifier.size(width, height)) {
        val gap = size.width / (bars * 2f - 1f)
        for (i in 0 until bars) {
            val phase = if (reduceMotion) 0.5f else (sin((t + i * 0.2f) * 2f * Math.PI).toFloat() + 1f) / 2f
            val h = size.height * (0.35f + 0.65f * phase)
            drawRoundRect(color, Offset(i * 2f * gap, (size.height - h) / 2f), Size(gap, h), CornerRadius(gap / 2f))
        }
    }
}
