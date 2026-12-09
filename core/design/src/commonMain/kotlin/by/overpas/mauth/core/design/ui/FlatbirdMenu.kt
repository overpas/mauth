package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

private val MenuMinWidth = 208.dp

@Composable
fun FlatbirdMenu(
    isExpanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isAnchorWidth: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FlatbirdTheme.colors
    BoxWithConstraints(modifier = modifier) {
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = onDismissRequest,
            modifier = Modifier.testTagsAsResourceId().then(
                if (isAnchorWidth) {
                    Modifier.width(maxWidth)
                } else {
                    Modifier.widthIn(min = MenuMinWidth)
                },
            ),
            offset = DpOffset(
                x = if (isAnchorWidth) {
                    0.dp
                } else {
                    (maxWidth - MenuMinWidth - Dimens.space2).coerceAtLeast(
                        Dimens.space2,
                    )
                },
                y = Dimens.space1,
            ),
            shape = FlatbirdTheme.shapes.medium,
            containerColor = colors.surfaceRaised,
            tonalElevation = 0.dp,
            shadowElevation = Dimens.shadowFloat,
            border = BorderStroke(Dimens.hairline, colors.line),
            content = content,
        )
    }
}
