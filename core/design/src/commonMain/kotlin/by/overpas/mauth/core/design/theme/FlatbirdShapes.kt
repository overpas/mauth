package by.overpas.mauth.core.design.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

internal val DefaultFlatbirdShapes: FlatbirdShapes =
    FlatbirdShapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(24.dp),
        sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        full = RoundedCornerShape(percent = 50),
    )

internal val LocalFlatbirdShapes = flatbirdLocal(DefaultFlatbirdShapes)

@Immutable
data class FlatbirdShapes(
    val small: Shape,
    val medium: Shape,
    val large: Shape,
    val extraLarge: Shape,
    val sheet: Shape,
    val full: Shape,
)
