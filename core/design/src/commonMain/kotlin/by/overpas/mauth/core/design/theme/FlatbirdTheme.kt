package by.overpas.mauth.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object FlatbirdTheme {

    val colors: FlatbirdColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFlatbirdColors.current

    val typography: FlatbirdTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalFlatbirdTypography.current

    val shapes: FlatbirdShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalFlatbirdShapes.current

    val motion: FlatbirdMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalFlatbirdMotion.current
}

@Composable
fun FlatbirdTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val isReduced = isReduceMotionEnabled()
    CompositionLocalProvider(
        LocalFlatbirdColors provides if (darkTheme) darkFlatbirdColors() else lightFlatbirdColors(),
        LocalFlatbirdTypography provides DefaultFlatbirdTypography,
        LocalFlatbirdShapes provides DefaultFlatbirdShapes,
        LocalFlatbirdMotion provides DefaultFlatbirdMotion.copy(isReduced = isReduced),
        content = content,
    )
}
