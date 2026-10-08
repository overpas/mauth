package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private val DividerInset = Dimens.space16 - Dimens.space1

@Composable
fun <T> ListGroup(
    items: List<T>,
    itemKey: (T) -> Any,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    val colors = FlatbirdTheme.colors
    val shape = FlatbirdTheme.shapes.large
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceRaised)
            .border(BorderStroke(Dimens.hairline, colors.line), shape),
    ) {
        items.forEachIndexed { index, item ->
            key(itemKey(item)) {
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .padding(start = DividerInset)
                            .fillMaxWidth()
                            .height(Dimens.hairline)
                            .background(colors.line),
                    )
                }
                itemContent(item)
            }
        }
    }
}
