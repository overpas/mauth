package by.overpas.mauth.feature.export.ui.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.FlatbirdCloseTopBar
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_codes_close_description
import by.overpas.mauth.core.strings.export_codes_title
import by.overpas.mauth.core.strings.export_single_codes_title
import by.overpas.mauth.feature.export.ExportCodesState
import by.overpas.mauth.feature.export.ExportWay
import by.overpas.mauth.feature.export.ui.ExportTags
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExportCodesContent(
    state: ExportCodesState,
    actions: ExportCodesActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdCloseTopBar(
            title = stringResource(
                when (state.way) {
                    ExportWay.TransferCodes -> Res.string.export_codes_title
                    ExportWay.SingleCodes -> Res.string.export_single_codes_title
                },
            ),
            closeDescription = stringResource(Res.string.export_codes_close_description),
            onCloseClick = actions.onCloseClick,
            closeTag = ExportTags.CODES_CLOSE_BUTTON,
            titleTag = ExportTags.CODES_TITLE,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space6)
                .testTag(ExportTags.CODES_ROOT_CONTAINER),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.space4),
        ) {
            CodesPosition(state = state)
            CodeImage(state = state)
            CodesHelp(state = state)
        }
        BottomActionBar {
            CodesNavigation(state = state, actions = actions)
        }
    }
}
