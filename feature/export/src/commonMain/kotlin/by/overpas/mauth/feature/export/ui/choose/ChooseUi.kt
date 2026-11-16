package by.overpas.mauth.feature.export.ui.choose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.FlatbirdTopBar
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_choose_back_description
import by.overpas.mauth.core.strings.export_choose_hint
import by.overpas.mauth.core.strings.export_choose_title
import by.overpas.mauth.feature.export.ExportChooseState
import by.overpas.mauth.feature.export.ui.ExportTags
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExportChooseContent(
    state: ExportChooseState,
    actions: ExportChooseActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdTopBar(
            title = stringResource(Res.string.export_choose_title),
            backDescription = stringResource(Res.string.export_choose_back_description),
            onBackClick = actions.onBackClick,
            backTag = ExportTags.CHOOSE_BACK_BUTTON,
            titleTag = ExportTags.CHOOSE_TITLE,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space6)
                .testTag(ExportTags.CHOOSE_ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space4),
        ) {
            ChooseHeader(
                state = state,
                onTickAllClick = actions.onTickAllClick,
            )
            ChooseGroup(
                items = state.items,
                onItemClick = actions.onTickClick,
            )
            if (state.unavailable.isNotEmpty()) {
                UnavailableSection(items = state.unavailable)
            }
        }
        BottomActionBar {
            if (!state.isShowEnabled) {
                FlatbirdText(
                    text = stringResource(Res.string.export_choose_hint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Dimens.space2)
                        .testTag(ExportTags.CHOOSE_HINT),
                    style = FlatbirdTheme.typography.bodySmall,
                    tone = FlatbirdTone.Secondary,
                    textAlign = TextAlign.Center,
                )
            }
            FlatbirdButton(
                text = showLabel(state),
                onClick = actions.onShowCodesClick,
                modifier = Modifier.testTag(ExportTags.CHOOSE_SHOW_BUTTON),
                enabled = state.isShowEnabled,
            )
        }
    }
}
