package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_error
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
internal fun FlatbirdFieldError(
    text: String,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(Dimens.space1),
        verticalAlignment = Alignment.Top,
    ) {
        FlatbirdIcon(
            icon = Res.drawable.ic_error,
            modifier = Modifier.padding(top = Dimens.spaceHalf),
            tone = FlatbirdTone.Error,
            size = Dimens.iconSmall,
        )
        FlatbirdText(
            text = text,
            modifier = textModifier,
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Error,
        )
    }
}
