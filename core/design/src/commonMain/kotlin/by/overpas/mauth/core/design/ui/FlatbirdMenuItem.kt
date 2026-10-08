package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun FlatbirdMenuItem(
    text: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.controlLarge)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = Dimens.space4, end = Dimens.space5),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIcon(
            icon = icon,
            tone = if (isDestructive) FlatbirdTone.Error else FlatbirdTone.Secondary,
        )
        FlatbirdText(
            text = text,
            style = FlatbirdTheme.typography.body,
            tone = if (isDestructive) FlatbirdTone.Error else FlatbirdTone.Default,
        )
    }
}
