package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_check
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private const val DIMMED_ALPHA = 0.6f

@Composable
fun TickBoxRow(
    isChecked: Boolean?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isChecked == null) DIMMED_ALPHA else 1f)
            .then(
                if (isChecked == null) {
                    Modifier
                } else {
                    Modifier.toggleable(
                        value = isChecked,
                        role = Role.Checkbox,
                        onValueChange = { onClick() },
                    )
                },
            )
            .padding(horizontal = Dimens.space4, vertical = Dimens.space3),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChecked != null) {
            TickBox(isChecked = isChecked)
        }
        content()
    }
}

@Composable
private fun TickBox(
    isChecked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.small
    Box(
        modifier = modifier
            .size(Dimens.tickBox)
            .background(if (isChecked) colors.ember else colors.surfaceRaised, shape)
            .border(
                BorderStroke(
                    Dimens.scannerStroke,
                    if (isChecked) colors.ember else colors.lineStrong,
                ),
                shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isChecked) {
            FlatbirdIcon(
                icon = Res.drawable.ic_check,
                tone = FlatbirdTone.Inverse,
                size = Dimens.iconSmall,
            )
        }
    }
}
