package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = Dimens.touch)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.space2),
        contentAlignment = Alignment.Center,
    ) {
        FlatbirdText(
            text = text,
            style = FlatbirdTheme.typography.button,
            tone = FlatbirdTone.Ember,
        )
    }
}
