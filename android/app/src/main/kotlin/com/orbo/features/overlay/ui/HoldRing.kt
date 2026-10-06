package com.orbo.features.overlay.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.orbo.shared.theme.Size as OrboSize

/** X1: 5 dp stroke, r 37 in an 80 dp box, sweeping from 12 o'clock. Progress, not decoration (stays under reduce motion). */
@Composable
fun HoldRing(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(OrboSize.holdRingBox)) {
        val stroke = OrboSize.holdRingStroke.toPx()
        val radius = 37.dp.toPx()
        val topLeft = Offset(size.width / 2f - radius, size.height / 2f - radius)
        drawArc(color, -90f, 360f * progress.coerceIn(0f, 1f), false, topLeft, Size(radius * 2f, radius * 2f), style = Stroke(stroke, cap = StrokeCap.Round))
    }
}
