package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun NoteBox(
    icon: DrawableResource,
    text: String,
    textTag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FlatbirdTheme.shapes.large)
            .background(FlatbirdTheme.colors.surfaceSunken)
            .padding(horizontal = Dimens.space4, vertical = Dimens.space3),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.Top,
    ) {
        FlatbirdIcon(icon = icon, modifier = Modifier.padding(top = Dimens.spaceHalf))
        FlatbirdText(
            text = text,
            modifier = Modifier.testTag(textTag),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
        )
    }
}
