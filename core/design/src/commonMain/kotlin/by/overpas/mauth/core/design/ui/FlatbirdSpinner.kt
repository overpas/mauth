package by.overpas.mauth.core.design.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private const val TURN_MILLIS = 900
private const val FULL_TURN = 360f
private const val ARC_SWEEP = 100f
private const val ARC_START = -90f
private const val STROKE_RATIO = 0.2f

@Composable
internal fun rememberSpinnerTurn(): State<Float> =
    if (FlatbirdTheme.motion.isReduced) {
        remember { mutableFloatStateOf(0f) }
    } else {
        rememberInfiniteTransition().animateFloat(
            initialValue = 0f,
            targetValue = FULL_TURN,
            animationSpec = infiniteRepeatable(
                tween(TURN_MILLIS, easing = LinearEasing),
                RepeatMode.Restart,
            ),
        )
    }

@Composable
internal fun FlatbirdSpinner(modifier: Modifier = Modifier) {
    val colors = FlatbirdTheme.colors
    val turn = rememberSpinnerTurn()
    Canvas(modifier = modifier.size(Dimens.icon)) {
        val strokeWidth = size.minDimension * STROKE_RATIO
        val inset = strokeWidth / 2
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        drawArc(
            color = colors.line,
            startAngle = 0f,
            sweepAngle = FULL_TURN,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
        drawArc(
            color = colors.ink,
            startAngle = ARC_START + turn.value,
            sweepAngle = ARC_SWEEP,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
    }
}
