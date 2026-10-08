package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun FlatbirdText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = FlatbirdTheme.typography.body,
    tone: FlatbirdTone = FlatbirdTone.Default,
    textAlign: TextAlign = TextAlign.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(color = tone.color(), textAlign = textAlign),
        overflow = overflow,
        maxLines = maxLines,
    )
}
