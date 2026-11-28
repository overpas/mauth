package by.overpas.mauth.core.design.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

internal class FocusRingElement(
    private val color: Color,
    private val shape: Shape,
) : ModifierNodeElement<FocusRingNode>() {

    override fun create(): FocusRingNode =
        FocusRingNode(color = color, shape = shape)

    override fun update(node: FocusRingNode) {
        node.update(color = color, shape = shape)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "focusRing"
        properties["color"] = color
        properties["shape"] = shape
    }

    override fun equals(other: Any?): Boolean =
        other is FocusRingElement && other.color == color && other.shape == shape

    override fun hashCode(): Int =
        31 * color.hashCode() + shape.hashCode()
}
