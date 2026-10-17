package by.overpas.mauth.core.design.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import by.overpas.mauth.core.design.theme.Dimens

internal fun DrawScope.scannerWindow(): Rect {
    val side = Dimens.scannerWindow.toPx()
    return Rect(
        offset = Offset((size.width - side) / 2f, (size.height - side) / 2f),
        size = Size(side, side),
    )
}
