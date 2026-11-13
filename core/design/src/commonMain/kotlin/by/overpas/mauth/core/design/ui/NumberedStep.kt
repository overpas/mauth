package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun NumberedStep(
    number: Int,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconStandalone + Dimens.space1)
                .border(
                    BorderStroke(Dimens.hairline, FlatbirdTheme.colors.lineStrong),
                    FlatbirdTheme.shapes.full,
                )
                .clearAndSetSemantics { },
            contentAlignment = Alignment.Center,
        ) {
            FlatbirdText(text = number.toString(), style = FlatbirdTheme.typography.label)
        }
        FlatbirdText(text = text, modifier = Modifier.padding(top = Dimens.spaceHalf))
    }
}
