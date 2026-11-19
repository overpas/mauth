package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

private const val DISABLED_ALPHA = 0.45f

private val ButtonIconSize = Dimens.icon - Dimens.spaceHalf

@Composable
fun FlatbirdButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: FlatbirdButtonVariant = FlatbirdButtonVariant.Primary,
    icon: DrawableResource? = null,
    enabled: Boolean = true,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.medium
    val fill = when (variant) {
        FlatbirdButtonVariant.Primary -> colors.ink
        FlatbirdButtonVariant.Secondary, FlatbirdButtonVariant.DangerOutline -> colors.surface
        FlatbirdButtonVariant.Danger -> colors.error
    }
    val tone = when (variant) {
        FlatbirdButtonVariant.Primary -> FlatbirdTone.Inverse
        FlatbirdButtonVariant.Secondary -> FlatbirdTone.Default
        FlatbirdButtonVariant.DangerOutline -> FlatbirdTone.Error
        FlatbirdButtonVariant.Danger -> FlatbirdTone.OnError
    }
    val border = when (variant) {
        FlatbirdButtonVariant.Secondary -> BorderStroke(Dimens.hairline, colors.lineStrong)

        FlatbirdButtonVariant.DangerOutline -> BorderStroke(Dimens.hairline, colors.error)

        FlatbirdButtonVariant.Primary, FlatbirdButtonVariant.Danger -> BorderStroke(
            Dimens.hairline,
            fill,
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.controlLarge)
            .focusRing(color = colors.focus, shape = shape)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(shape)
            .background(fill)
            .border(border, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.space5),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space2, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            FlatbirdIcon(icon = icon, tone = tone, size = ButtonIconSize)
        }
        FlatbirdText(text = text, style = FlatbirdTheme.typography.button, tone = tone)
    }
}
