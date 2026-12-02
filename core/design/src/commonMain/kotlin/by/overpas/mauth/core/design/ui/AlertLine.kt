package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_warning
import by.overpas.mauth.core.design.theme.Dimens

@Composable
fun AlertLine(
    text: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
        verticalAlignment = Alignment.Top,
    ) {
        FlatbirdIcon(
            icon = Res.drawable.ic_warning,
            tone = FlatbirdTone.Error,
        )
        FlatbirdText(
            text = text,
            modifier = Modifier.testTag(tag),
            tone = FlatbirdTone.Error,
        )
    }
}
