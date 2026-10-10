package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun FlatbirdIconButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: FlatbirdTone = FlatbirdTone.Default,
    size: Dp = Dimens.controlMedium,
    iconSize: Dp = Dimens.icon,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(FlatbirdTheme.shapes.full)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdIcon(icon = icon, tone = tone, size = iconSize, contentDescription = contentDescription)
    }
}
