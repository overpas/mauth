package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun FlatbirdMenuDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(vertical = Dimens.space2)
            .fillMaxWidth()
            .height(Dimens.hairline)
            .background(FlatbirdTheme.colors.line),
    )
}
