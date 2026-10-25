package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun CodeProgress(
    marks: List<Boolean>,
    description: String,
    markTag: (Int) -> String,
    modifier: Modifier = Modifier,
) {
    val colors = FlatbirdTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(Dimens.space1),
    ) {
        marks.forEachIndexed { index, isRead ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(Dimens.codeMark)
                    .clip(FlatbirdTheme.shapes.full)
                    .background(if (isRead) colors.ember else colors.line)
                    .testTag(markTag(index)),
            )
        }
    }
}
