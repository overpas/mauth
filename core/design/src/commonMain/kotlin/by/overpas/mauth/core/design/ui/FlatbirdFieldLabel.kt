package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
internal fun FlatbirdFieldLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    FlatbirdText(text = text, modifier = modifier, style = FlatbirdTheme.typography.label)
}

@Composable
internal fun FlatbirdFieldHint(
    text: String,
    modifier: Modifier = Modifier,
) {
    FlatbirdText(
        text = text,
        modifier = modifier,
        style = FlatbirdTheme.typography.caption,
        tone = FlatbirdTone.Muted,
    )
}
