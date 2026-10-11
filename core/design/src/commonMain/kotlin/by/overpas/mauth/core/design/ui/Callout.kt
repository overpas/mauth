package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_error
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun Callout(
    title: String,
    body: String,
    titleTag: String,
    bodyTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.medium
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.errorSoft)
            .border(Dimens.hairline, colors.line, shape)
            .padding(horizontal = Dimens.space5, vertical = Dimens.space4)
            .semantics { liveRegion = LiveRegionMode.Assertive },
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.Top,
    ) {
        FlatbirdIcon(
            icon = Res.drawable.ic_error,
            modifier = Modifier.padding(top = Dimens.spaceHalf),
            tone = FlatbirdTone.Error,
        )
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.space1)) {
            FlatbirdText(
                text = title,
                modifier = Modifier.testTag(titleTag),
                style = FlatbirdTheme.typography.title3,
            )
            FlatbirdText(text = body, modifier = Modifier.testTag(bodyTag))
        }
    }
}
