package by.overpas.mauth.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun FlatbirdMaterialTheme(content: @Composable () -> Unit) {
    val colors = FlatbirdTheme.colors
    val typography = FlatbirdTheme.typography
    MaterialTheme(
        colorScheme = remember(colors) { colors.toMaterialColorScheme() },
        typography = remember(typography) { typography.toMaterialTypography() },
        content = content,
    )
}
