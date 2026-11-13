package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = Dimens.space4,
                top = Dimens.space6,
                end = Dimens.space4,
                bottom = Dimens.space4,
            ),
        verticalArrangement = Arrangement.spacedBy(Dimens.space1),
    ) {
        FlatbirdText(text = title, style = FlatbirdTheme.typography.title1)
        if (hint != null) {
            FlatbirdText(
                text = hint,
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
        }
    }
}
