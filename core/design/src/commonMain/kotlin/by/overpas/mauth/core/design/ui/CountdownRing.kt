package by.overpas.mauth.core.design.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private const val TICK_MILLIS = 1000
private const val DESIGN_SIZE = 40f
private const val RING_INSET = 2f
private const val RING_RADIUS = 11f
private const val RING_STROKE = 3f
private const val TABULAR_NUMBERS = "tnum"

@Composable
fun CountdownRing(
    secondsLeft: Int,
    periodSeconds: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val isReduced = FlatbirdTheme.motion.isReduced
    val total = periodSeconds.coerceAtLeast(1)
    val remaining = remember { Animatable(secondsLeft.toFloat() / total) }
    LaunchedEffect(key1 = secondsLeft, key2 = total, key3 = isReduced) {
        remaining.snapTo(secondsLeft.toFloat() / total)
        if (!isReduced) {
            remaining.animateTo(
                targetValue = (secondsLeft - 1).coerceAtLeast(0).toFloat() / total,
                animationSpec = tween(durationMillis = TICK_MILLIS, easing = LinearEasing),
            )
        }
    }
    Box(
        modifier = modifier
            .size(Dimens.controlMedium)
            .semantics(mergeDescendants = true) { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unit = size.width / DESIGN_SIZE
            val stroke = Stroke(width = RING_STROKE * unit)
            drawRoundRect(
                color = colors.surfaceSunken,
                topLeft = Offset(RING_INSET * unit, RING_INSET * unit),
                size = Size((DESIGN_SIZE - 2 * RING_INSET) * unit, (DESIGN_SIZE - 2 * RING_INSET) * unit),
                cornerRadius = CornerRadius(RING_RADIUS * unit),
                style = stroke,
            )
            val fraction = remaining.value.coerceIn(0f, 1f)
            if (fraction > 0f) {
                val outline = Path().apply {
                    val near = RING_INSET * unit
                    val far = (DESIGN_SIZE - RING_INSET) * unit
                    val diameter = 2 * RING_RADIUS * unit
                    moveTo(DESIGN_SIZE / 2 * unit, near)
                    lineTo(far - RING_RADIUS * unit, near)
                    arcTo(
                        rect = Rect(left = far - diameter, top = near, right = far, bottom = near + diameter),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(far, far - RING_RADIUS * unit)
                    arcTo(
                        rect = Rect(left = far - diameter, top = far - diameter, right = far, bottom = far),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(near + RING_RADIUS * unit, far)
                    arcTo(
                        rect = Rect(left = near, top = far - diameter, right = near + diameter, bottom = far),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(near, near + RING_RADIUS * unit)
                    arcTo(
                        rect = Rect(left = near, top = near, right = near + diameter, bottom = near + diameter),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(DESIGN_SIZE / 2 * unit, near)
                }
                val measure = PathMeasure().apply { setPath(outline, false) }
                val visible = Path()
                measure.getSegment(
                    startDistance = measure.length * (1f - fraction),
                    stopDistance = measure.length,
                    destination = visible,
                    startWithMoveTo = true,
                )
                drawPath(path = visible, color = colors.inkSecondary, style = stroke)
            }
        }
        FlatbirdText(
            text = secondsLeft.toString(),
            style = FlatbirdTheme.typography.label.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = TABULAR_NUMBERS,
            ),
        )
    }
}
