package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier

@Composable
@NonRestartableComposable
fun ConfirmationSheet(
    title: String,
    onDismissRequest: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    titleTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    FlatbirdSheet(
        title = title,
        onDismissRequest = onDismissRequest,
        actions = actions,
        modifier = modifier,
        titleTag = titleTag,
        content = content,
    )
}
