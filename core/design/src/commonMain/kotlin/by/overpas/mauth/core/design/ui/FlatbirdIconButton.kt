package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
    size: FlatbirdIconButtonSize = FlatbirdIconButtonSize.Medium,
    variant: FlatbirdIconButtonVariant = FlatbirdIconButtonVariant.Ghost,
    isActive: Boolean = false,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.full
    val buttonSize = when (size) {
        FlatbirdIconButtonSize.Large -> Dimens.controlLarge
        FlatbirdIconButtonSize.Medium -> Dimens.controlMedium
        FlatbirdIconButtonSize.Small -> Dimens.controlSmall
    }
    val isOutlined = variant == FlatbirdIconButtonVariant.Secondary
    Box(
        modifier = modifier
            .size(buttonSize)
            .focusRing(color = colors.focus, shape = shape)
            .clip(shape)
            .background(if (isActive) colors.ink else colors.surface.copy(alpha = 0f))
            .then(
                if (isOutlined) {
                    Modifier.border(
                        width = Dimens.hairline,
                        color = colors.lineStrong,
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (isOutlined) Modifier.semantics { selected = isActive } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdIcon(
            icon = icon,
            tone = if (isActive) FlatbirdTone.Inverse else tone,
            contentDescription = contentDescription,
        )
    }
}
