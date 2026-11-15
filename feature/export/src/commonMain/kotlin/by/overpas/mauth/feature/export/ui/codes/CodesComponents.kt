package by.overpas.mauth.feature.export.ui.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.CodeProgress
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdQrCode
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.SecureContent
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_codes_accounts
import by.overpas.mauth.core.strings.export_codes_done_label
import by.overpas.mauth.core.strings.export_codes_help
import by.overpas.mauth.core.strings.export_codes_next_label
import by.overpas.mauth.core.strings.export_codes_position
import by.overpas.mauth.core.strings.export_codes_previous_label
import by.overpas.mauth.core.strings.export_codes_qr_description
import by.overpas.mauth.feature.export.ExportCodesState
import by.overpas.mauth.feature.export.ui.ExportTags
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CodesPosition(
    state: ExportCodesState,
    modifier: Modifier = Modifier,
) {
    val position = stringResource(Res.string.export_codes_position, state.number, state.total)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.space3),
    ) {
        FlatbirdText(
            text = position,
            modifier = Modifier.testTag(ExportTags.CODES_POSITION),
            style = FlatbirdTheme.typography.label,
            tone = FlatbirdTone.Secondary,
        )
        CodeProgress(
            marks = List(state.total) { index -> index == state.number - 1 },
            description = position,
            markTag = { index -> ExportTags.indexed(ExportTags.CODES_PROGRESS_MARK, index) },
        )
    }
}

@Composable
internal fun CodeImage(
    state: ExportCodesState,
    modifier: Modifier = Modifier,
) {
    SecureContent(modifier = modifier.size(Dimens.qrCode)) {
        if (state.text.isNotEmpty()) {
            FlatbirdQrCode(
                text = state.text,
                contentDescription = stringResource(
                    Res.string.export_codes_qr_description,
                    state.number,
                    state.total,
                ),
                modifier = Modifier.testTag(ExportTags.CODES_QR),
            )
        }
    }
}

@Composable
internal fun CodesHelp(
    state: ExportCodesState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.space2),
    ) {
        FlatbirdText(
            text = pluralStringResource(
                Res.plurals.export_codes_accounts,
                state.accountCount,
                state.accountCount,
            ),
            modifier = Modifier.testTag(ExportTags.CODES_ACCOUNTS),
            style = FlatbirdTheme.typography.bodyStrong,
        )
        FlatbirdText(
            text = stringResource(Res.string.export_codes_help),
            modifier = Modifier.testTag(ExportTags.CODES_HELP),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun CodesNavigation(
    state: ExportCodesState,
    actions: ExportCodesActions,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Dimens.space3)) {
        if (state.total > 1) {
            FlatbirdButton(
                text = stringResource(Res.string.export_codes_previous_label),
                onClick = actions.onPreviousClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag(ExportTags.CODES_PREVIOUS_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
                enabled = state.number > 1,
            )
        }
        if (state.number < state.total) {
            FlatbirdButton(
                text = stringResource(Res.string.export_codes_next_label),
                onClick = actions.onNextClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag(ExportTags.CODES_NEXT_BUTTON),
            )
        } else {
            FlatbirdButton(
                text = stringResource(Res.string.export_codes_done_label),
                onClick = actions.onDoneClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag(ExportTags.CODES_DONE_BUTTON),
            )
        }
    }
}
