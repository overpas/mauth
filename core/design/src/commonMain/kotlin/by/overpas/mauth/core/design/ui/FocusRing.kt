package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

internal fun Modifier.focusRing(
    color: Color,
    shape: Shape,
): Modifier =
    this then FocusRingElement(color = color, shape = shape)
