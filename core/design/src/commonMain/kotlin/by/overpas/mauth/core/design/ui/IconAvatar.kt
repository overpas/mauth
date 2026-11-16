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
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun IconAvatar(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.controlMedium,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(FlatbirdTheme.shapes.full)
            .background(FlatbirdTheme.colors.surfaceSunken),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdIcon(icon = icon)
    }
}
