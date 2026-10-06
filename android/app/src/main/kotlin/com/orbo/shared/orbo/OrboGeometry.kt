// Gumdrop geometry, verbatim from design/v1/assets/orbo-gumdrop/svg (100×100 unit space). Fill #FFD400, ink #1E1B16.
package com.orbo.shared.orbo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform

internal val OrboBodyColor = Color(0xFFFFD400)
internal val OrboInkColor = Color(0xFF1E1B16)
internal val OrboEdgeShadow = Color(0x47463200)

/** Body: `M50 10 C76 10 90 36 90 60 C90 82 72 92 50 92 C28 92 10 82 10 60 C10 36 24 10 50 10 Z`. */
internal val BodyPath: Path = Path().apply {
    moveTo(50f, 10f)
    cubicTo(76f, 10f, 90f, 36f, 90f, 60f)
    cubicTo(90f, 82f, 72f, 92f, 50f, 92f)
    cubicTo(28f, 92f, 10f, 82f, 10f, 60f)
    cubicTo(10f, 36f, 24f, 10f, 50f, 10f)
    close()
}

internal enum class EyeStyle { Open, HappyArcs, HalfLids }

internal data class Pose(
    val eyeOffset: Offset = Offset.Zero,
    val eyeScale: Float = 1f,
    val eyes: EyeStyle = EyeStyle.Open,
    val arm: Arm? = null,
)

internal enum class Arm { Pointing, Waving }

/** Static pose per state (design/v1/README.md "States" eye column and arm notes). */
internal fun poseFor(state: OrboState): Pose = when (state) {
    OrboState.Idle, OrboState.Speaking -> Pose()
    OrboState.Listening -> Pose(eyeScale = 1.2f)
    OrboState.Thinking -> Pose(eyeOffset = Offset(3f, -4f))
    OrboState.Pointing -> Pose(eyeOffset = Offset(4f, 1f), arm = Arm.Pointing)
    OrboState.StepIn -> Pose(eyeScale = 1.12f)
    OrboState.Sleepy -> Pose(eyeOffset = Offset(0f, 3f), eyes = EyeStyle.HalfLids)
    OrboState.Waving -> Pose(eyes = EyeStyle.HappyArcs, arm = Arm.Waving)
}

/** Soft glow behind the body: radial #FFD400 60% → 0, reaching 24% past each edge, drawn at 50% opacity. */
internal fun DrawScope.drawGlow(opacity: Float, scale: Float) {
    val center = Offset(50f, 56f)
    val radius = 74f * scale
    drawCircle(
        brush = Brush.radialGradient(listOf(OrboBodyColor.copy(alpha = 0.6f), OrboBodyColor.copy(alpha = 0f)), center, radius),
        radius = radius, center = center, alpha = opacity,
    )
}

/** Edge shadow so Orbo holds up on light grounds: `drop-shadow(0 2px 3px rgba(70,50,0,.28))`, approximated. */
internal fun DrawScope.drawEdgeShadow() {
    translate(0f, 2f) { drawPath(BodyPath, OrboEdgeShadow) }
}

internal fun DrawScope.drawArm(arm: Arm, armPhase: Float) {
    when (arm) {
        // Pointing: anchor (82,62), ellipse cx 10 rx 15 ry 8; stretches scaleX 0.8 → 1.25 from its left edge.
        Arm.Pointing -> withTransform({ translate(82f, 62f); scale(armPhase, 1f, Offset(-5f, 0f)) }) {
            drawOval(OrboBodyColor, Offset(-5f, -8f), Size(30f, 16f))
        }
        // Waving: anchor (80,50), base rotate −50°, ellipse cx 8 rx 13 ry 7.5; rotates −20° ↔ +25°.
        Arm.Waving -> withTransform({ translate(80f, 50f); rotate(-50f + armPhase, Offset.Zero) }) {
            drawOval(OrboBodyColor, Offset(-5f, -7.5f), Size(26f, 15f))
        }
    }
}

internal fun DrawScope.drawShine() {
    rotate(-28f, Offset(33f, 27f)) { drawOval(Color.White.copy(alpha = 0.55f), Offset(27f, 23.6f), Size(12f, 6.8f)) }
}

/** Eyes at (37,54) and (63,54): ellipse rx 6.5 ry 9.5, highlight r 2.2 at (−2, −3.6). [blink] scales eye height. */
internal fun DrawScope.drawEyes(pose: Pose, blink: Float) {
    for (cx in listOf(37f, 63f)) {
        val c = Offset(cx + pose.eyeOffset.x, 54f + pose.eyeOffset.y)
        when (pose.eyes) {
            EyeStyle.HappyArcs -> drawPath(
                Path().apply { moveTo(c.x - 7f, c.y + 3f); quadraticTo(c.x, c.y - 8f, c.x + 7f, c.y + 3f) },
                OrboInkColor, style = Stroke(width = 4f, cap = StrokeCap.Round),
            )
            EyeStyle.Open, EyeStyle.HalfLids -> withTransform({ scale(pose.eyeScale, pose.eyeScale * blink, c) }) {
                drawOval(OrboInkColor, Offset(c.x - 6.5f, c.y - 9.5f), Size(13f, 19f))
                drawCircle(Color.White, 2.2f, Offset(c.x - 2f, c.y - 3.6f))
                if (pose.eyes == EyeStyle.HalfLids) {
                    drawRect(OrboBodyColor, Offset(c.x - 14f, c.y - 19f), Size(28f, 17.5f))
                    drawPath(
                        Path().apply { moveTo(c.x - 10f, c.y - 1.5f); quadraticTo(c.x, c.y + 1f, c.x + 10f, c.y - 1.5f) },
                        OrboInkColor, style = Stroke(width = 2.6f, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}
