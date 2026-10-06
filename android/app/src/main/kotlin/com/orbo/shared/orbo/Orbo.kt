package com.orbo.shared.orbo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp

/**
 * The Orbo character (direction 1a "Gumdrop"), drawn from the approved geometry and animated per the motion
 * spec. [mirrored] faces left (pointing at a target on the left). [reduceMotion] swaps loops for static poses.
 * The screen-level motion (zoom to center, snapping, scrim) is done by the callers (design/v1/README.md K2–K4).
 */
@Composable
fun Orbo(
    state: OrboState,
    size: Dp,
    modifier: Modifier = Modifier,
    glow: Boolean = true,
    mirrored: Boolean = false,
    reduceMotion: Boolean = rememberReduceMotion(),
    contentDescription: String? = null,
) {
    val animated = !reduceMotion
    val transition = rememberInfiniteTransition(label = "orbo")
    val loopT by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(durationMs(state).coerceAtLeast(1), easing = LinearEasing)), label = "loop",
    )
    val blinkT by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "blink")
    val armT by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (state == OrboState.Waving) 700 else 1400, easing = LinearEasing)), label = "arm",
    )
    val oneShot = remember(state) { Animatable(0f) }
    LaunchedEffect(state, animated) {
        if (animated && !loops(state)) oneShot.animateTo(1f, tween(durationMs(state), easing = LinearEasing))
        else oneShot.snapTo(1f)
    }
    val frame = when {
        !animated -> staticFrame(state)
        loops(state) -> frameAt(state, loopT)
        else -> frameAt(state, oneShot.value)
    }
    val pose = poseFor(state)
    val blink = if (animated && pose.eyes == EyeStyle.Open && state != OrboState.Listening) blinkAt(blinkT) else 1f
    val (glowOpacity, glowScale) = if (animated && state == OrboState.Listening) glowPulse(loopT) else 0.55f to 1f
    // Arm phase: pointing stretches scaleX 0.8 → 1.25 → 0.8; waving rotates −20° → +25° → −20°.
    val armPhase = when (pose.arm) {
        Arm.Pointing -> if (animated) 0.8f + 0.45f * triangle(armT) else 1f
        Arm.Waving -> if (animated) -20f + 45f * triangle(armT) else 0f
        null -> 0f
    }
    val semantics = if (contentDescription != null) modifier.semantics { this.contentDescription = contentDescription } else modifier
    Canvas(semantics.size(size)) {
        val unit = this.size.minDimension / 100f
        withTransform({
            scale(unit, unit, Offset.Zero)
            if (mirrored) scale(-1f, 1f, Offset(50f, 50f))
        }) {
            if (glow) drawGlow(glowOpacity * 0.5f / 0.55f, glowScale)
            withTransform({
                translate(frame.translateX * 100f, frame.translateY * 100f)
                rotate(frame.rotate, Offset(50f, 90f))
                scale(frame.scaleX, frame.scaleY, Offset(50f, 90f))
            }) {
                if (frame.opacity < 1f) return@withTransform drawBodyFaded(pose, blink, armPhase, frame.opacity)
                pose.arm?.let { drawArm(it, armPhase) }
                drawEdgeShadow()
                drawPath(BodyPath, OrboBodyColor)
                drawShine()
                drawEyes(pose, blink)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBodyFaded(pose: Pose, blink: Float, armPhase: Float, alpha: Float) {
    drawContext.canvas.saveLayer(drawContext.size.toRect(), androidx.compose.ui.graphics.Paint().apply { this.alpha = alpha })
    pose.arm?.let { drawArm(it, armPhase) }
    drawPath(BodyPath, OrboBodyColor)
    drawShine()
    drawEyes(pose, blink)
    drawContext.canvas.restore()
}

/** 0 → 1 → 0 over one cycle. */
private fun triangle(t: Float): Float = if (t < 0.5f) t * 2f else (1f - t) * 2f
