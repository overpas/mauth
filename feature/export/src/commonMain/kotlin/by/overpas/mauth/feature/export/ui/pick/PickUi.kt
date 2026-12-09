package by.overpas.mauth.feature.export.ui.pick

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdCloseTopBar
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_pick_close_description
import by.overpas.mauth.core.strings.export_pick_intro
import by.overpas.mauth.core.strings.export_pick_title
import by.overpas.mauth.feature.export.ui.ExportTags
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExportPickContent(
    actions: ExportPickActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdCloseTopBar(
            title = stringResource(Res.string.export_pick_title),
            closeDescription = stringResource(Res.string.export_pick_close_description),
            onCloseClick = actions.onCloseClick,
            closeTag = ExportTags.PICK_CLOSE_BUTTON,
            titleTag = ExportTags.PICK_TITLE,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space8)
                .testTag(ExportTags.PICK_ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space6),
        ) {
            FlatbirdText(
                text = stringResource(Res.string.export_pick_intro),
                modifier = Modifier
                    .padding(top = Dimens.space2)
                    .testTag(ExportTags.PICK_INTRO),
                tone = FlatbirdTone.Secondary,
            )
            ExportWaysSection(
                onTransferCodesClick = actions.onTransferCodesClick,
                onSingleCodesClick = actions.onSingleCodesClick,
            )
        }
    }
}
