package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import org.jetbrains.compose.resources.DrawableResource

private val HandleWidth = Dimens.space8
private val HandleHeight = Dimens.space1
private val SheetBottomPadding = 28.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlatbirdSheet(
    title: String,
    onDismissRequest: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    iconTone: FlatbirdTone = FlatbirdTone.Secondary,
    titleTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FlatbirdTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = FlatbirdTheme.shapes.sheet,
        containerColor = colors.surfaceRaised,
        scrimColor = colors.scrim,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = Dimens.space2, bottom = Dimens.space4)
                    .width(HandleWidth)
                    .height(HandleHeight)
                    .clip(FlatbirdTheme.shapes.full)
                    .background(colors.lineStrong),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .testTagsAsResourceId()
                .fillMaxWidth()
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = SheetBottomPadding),
        ) {
            if (icon != null) {
                FlatbirdIcon(
                    icon = icon,
                    modifier = Modifier.padding(bottom = Dimens.space2),
                    tone = iconTone,
                    size = Dimens.iconLarge,
                )
            }
            FlatbirdText(
                text = title,
                modifier = if (titleTag != null) Modifier.testTag(titleTag) else Modifier,
                style = FlatbirdTheme.typography.title2,
            )
            Spacer(modifier = Modifier.height(Dimens.space2))
            content()
            Column(
                modifier = Modifier.padding(top = Dimens.space6),
                verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                content = actions,
            )
        }
    }
}
