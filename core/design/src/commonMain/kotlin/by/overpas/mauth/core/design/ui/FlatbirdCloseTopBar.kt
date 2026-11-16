package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_close
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun FlatbirdCloseTopBar(
    title: String,
    closeDescription: String,
    onCloseClick: () -> Unit,
    closeTag: String,
    titleTag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.topBar)
            .padding(horizontal = Dimens.space1),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIconButton(
            icon = Res.drawable.ic_close,
            contentDescription = closeDescription,
            onClick = onCloseClick,
            modifier = Modifier.testTag(closeTag),
            size = FlatbirdIconButtonSize.Large,
        )
        FlatbirdText(
            text = title,
            modifier = Modifier
                .semantics { heading() }
                .testTag(titleTag),
            style = FlatbirdTheme.typography.title2,
        )
    }
}
