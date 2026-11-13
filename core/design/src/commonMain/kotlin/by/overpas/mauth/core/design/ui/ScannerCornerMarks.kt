package by.overpas.mauth.core.design.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import by.overpas.mauth.core.design.theme.Dimens

private const val CORNER_START_ANGLE = 180f
private const val CORNER_SWEEP_ANGLE = 90f

internal fun DrawScope.drawScannerCornerMarks(
    color: Color,
    window: Rect,
    radius: Float,
) {
    val mark = Dimens.scannerCornerMark.toPx()
    val corner = Path().apply {
        moveTo(0f, mark)
        lineTo(0f, radius)
        arcTo(
            rect = Rect(Offset.Zero, Size(radius * 2f, radius * 2f)),
            startAngleDegrees = CORNER_START_ANGLE,
            sweepAngleDegrees = CORNER_SWEEP_ANGLE,
            forceMoveTo = false,
        )
        lineTo(mark, 0f)
    }
    val style = Stroke(width = Dimens.scannerStroke.toPx(), cap = StrokeCap.Round)
    listOf(
        Offset(window.left, window.top) to Offset(1f, 1f),
        Offset(window.right, window.top) to Offset(-1f, 1f),
        Offset(window.left, window.bottom) to Offset(1f, -1f),
        Offset(window.right, window.bottom) to Offset(-1f, -1f),
    ).forEach { (origin, direction) ->
        withTransform({
            translate(origin.x, origin.y)
            scale(scaleX = direction.x, scaleY = direction.y, pivot = Offset.Zero)
        }) {
            drawPath(path = corner, color = color, style = style)
        }
    }
}
