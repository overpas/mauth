package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_arrow_left
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun FlatbirdTopBar(
    title: String,
    backDescription: String,
    onBackClick: () -> Unit,
    backTag: String,
    modifier: Modifier = Modifier,
    titleTag: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.topBar)
            .padding(horizontal = Dimens.space1),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.controlLarge)
                .clip(FlatbirdTheme.shapes.full)
                .clickable(role = Role.Button, onClick = onBackClick)
                .testTag(backTag),
            contentAlignment = Alignment.Center,
        ) {
            FlatbirdIcon(
                icon = Res.drawable.ic_arrow_left,
                tone = FlatbirdTone.Default,
                size = Dimens.iconStandalone,
                contentDescription = backDescription,
            )
        }
        FlatbirdText(
            text = title,
            modifier = Modifier
                .semantics { heading() }
                .then(if (titleTag != null) Modifier.testTag(titleTag) else Modifier),
            style = FlatbirdTheme.typography.title2,
        )
    }
}
