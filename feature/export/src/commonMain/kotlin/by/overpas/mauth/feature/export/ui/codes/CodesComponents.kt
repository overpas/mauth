package by.overpas.mauth.feature.export.ui.codes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Avatar
import by.overpas.mauth.core.design.ui.CodeProgress
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdQrCode
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.design.ui.ProgressLine
import by.overpas.mauth.core.design.ui.SecureContent
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_codes_accounts
import by.overpas.mauth.core.strings.export_codes_done_label
import by.overpas.mauth.core.strings.export_codes_help
import by.overpas.mauth.core.strings.export_codes_next_label
import by.overpas.mauth.core.strings.export_codes_position
import by.overpas.mauth.core.strings.export_codes_previous_label
import by.overpas.mauth.core.strings.export_codes_qr_description
import by.overpas.mauth.core.strings.export_single_codes_help
import by.overpas.mauth.core.strings.export_single_codes_qr_description
import by.overpas.mauth.feature.export.ExportAccountItem
import by.overpas.mauth.feature.export.ExportCodesState
import by.overpas.mauth.feature.export.ExportWay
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
        when (state.way) {
            ExportWay.TransferCodes -> CodeProgress(
                marks = state.marks,
                description = position,
                markTag = { index -> ExportTags.indexed(ExportTags.CODES_PROGRESS_MARK, index) },
            )

            ExportWay.SingleCodes -> ProgressLine(
                fraction = state.progress,
                description = position,
                modifier = Modifier.testTag(ExportTags.CODES_PROGRESS_LINE),
            )
        }
    }
}

@Composable
internal fun CodeImage(
    state: ExportCodesState,
    modifier: Modifier = Modifier,
) {
    SecureContent(modifier = modifier.size(Dimens.qrCode)) {
        state.text?.let { text ->
            FlatbirdQrCode(
                text = text.value,
                contentDescription = stringResource(
                    when (state.way) {
                        ExportWay.TransferCodes -> Res.string.export_codes_qr_description
                        ExportWay.SingleCodes -> Res.string.export_single_codes_qr_description
                    },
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
        when (state.way) {
            ExportWay.TransferCodes -> FlatbirdText(
                text = pluralStringResource(
                    Res.plurals.export_codes_accounts,
                    state.accountCount,
                    state.accountCount,
                ),
                modifier = Modifier.testTag(ExportTags.CODES_ACCOUNTS),
                style = FlatbirdTheme.typography.bodyStrong,
            )

            ExportWay.SingleCodes -> state.account?.let { account ->
                CodesAccount(account = account)
            }
        }
        FlatbirdText(
            text = stringResource(
                when (state.way) {
                    ExportWay.TransferCodes -> Res.string.export_codes_help
                    ExportWay.SingleCodes -> Res.string.export_single_codes_help
                },
            ),
            modifier = Modifier.testTag(ExportTags.CODES_HELP),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CodesAccount(
    account: ExportAccountItem,
    modifier: Modifier = Modifier,
) {
    ListGroup(
        items = listOf(account),
        itemKey = ExportAccountItem::id,
        modifier = modifier,
    ) { item ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.space4, vertical = Dimens.space3),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(initial = item.initial, size = Dimens.controlMedium)
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf)) {
                FlatbirdText(
                    text = item.title,
                    modifier = Modifier.testTag(ExportTags.CODES_ACCOUNT_TITLE),
                    style = FlatbirdTheme.typography.bodyStrong,
                )
                item.subtitle?.let { subtitle ->
                    FlatbirdText(
                        text = subtitle,
                        modifier = Modifier.testTag(ExportTags.CODES_ACCOUNT_SUBTITLE),
                        style = FlatbirdTheme.typography.bodySmall,
                        tone = FlatbirdTone.Secondary,
                    )
                }
            }
        }
    }
}

@Composable
internal fun CodesNavigation(
    state: ExportCodesState,
    actions: ExportCodesActions,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Dimens.space3)) {
        if (state.isPreviousShown) {
            FlatbirdButton(
                text = stringResource(Res.string.export_codes_previous_label),
                onClick = actions.onPreviousClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag(ExportTags.CODES_PREVIOUS_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
                enabled = state.isPreviousEnabled,
            )
        }
        if (!state.isLastCode) {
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
