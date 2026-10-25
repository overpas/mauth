package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun Avatar(
    initial: String,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.controlSmall,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(FlatbirdTheme.shapes.full)
            .background(FlatbirdTheme.colors.surfaceSunken),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdText(text = initial, style = FlatbirdTheme.typography.label)
    }
}
