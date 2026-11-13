package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.dp

private val FocusRingWidth = 2.dp
private val FocusRingOffset = 2.dp

internal class FocusRingNode(
    color: Color,
    shape: Shape,
) : Modifier.Node(),
    FocusEventModifierNode,
    DrawModifierNode {

    private val color = mutableStateOf(color)
    private val shape = mutableStateOf(shape)
    private val focused = mutableStateOf(false)

    fun update(
        color: Color,
        shape: Shape,
    ) {
        this.color.value = color
        this.shape.value = shape
    }

    override fun onFocusEvent(focusState: FocusState) {
        focused.value = focusState.isFocused
    }

    override fun ContentDrawScope.draw() {
        if (focused.value) {
            val strokeWidth = FocusRingWidth.toPx()
            val inset = FocusRingOffset.toPx() + strokeWidth / 2
            val outline = shape.value.createOutline(
                size = Size(size.width + inset * 2, size.height + inset * 2),
                layoutDirection = layoutDirection,
                density = this,
            )
            translate(left = -inset, top = -inset) {
                drawOutline(
                    outline = outline,
                    color = color.value,
                    style = Stroke(width = strokeWidth),
                )
            }
        }
        drawContent()
    }
}
