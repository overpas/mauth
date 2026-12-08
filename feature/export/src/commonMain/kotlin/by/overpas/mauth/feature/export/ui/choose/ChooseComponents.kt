package by.overpas.mauth.feature.export.ui.choose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Avatar
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.design.ui.TextAction
import by.overpas.mauth.core.design.ui.TickBoxRow
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_accounts_count
import by.overpas.mauth.core.strings.export_choose_show_empty_label
import by.overpas.mauth.core.strings.export_choose_show_label
import by.overpas.mauth.core.strings.export_choose_show_single_label
import by.overpas.mauth.core.strings.export_choose_tick_all_label
import by.overpas.mauth.core.strings.export_choose_ticked_line
import by.overpas.mauth.core.strings.export_choose_unavailable_heading
import by.overpas.mauth.core.strings.export_choose_unavailable_message
import by.overpas.mauth.core.strings.export_choose_untick_all_label
import by.overpas.mauth.core.strings.export_codes_count
import by.overpas.mauth.feature.export.ExportAccountItem
import by.overpas.mauth.feature.export.ExportChooseState
import by.overpas.mauth.feature.export.ExportWay
import by.overpas.mauth.feature.export.ui.ExportTags
import by.overpas.mauth.feature.export.ui.text
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ChooseHeader(
    state: ExportChooseState,
    onTickAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = Dimens.space2),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdText(
            text = stringResource(
                Res.string.export_choose_ticked_line,
                state.tickedCount,
                state.totalCount,
            ),
            modifier = Modifier.testTag(ExportTags.CHOOSE_TICKED_LINE),
            style = FlatbirdTheme.typography.label,
        )
        if (state.isTickAllAvailable) {
            TextAction(
                text = if (state.isTickAllShown) {
                    stringResource(Res.string.export_choose_tick_all_label)
                } else {
                    stringResource(Res.string.export_choose_untick_all_label)
                },
                onClick = onTickAllClick,
                modifier = Modifier.testTag(ExportTags.CHOOSE_TICK_ALL_BUTTON),
            )
        }
    }
}

@Composable
internal fun ChooseGroup(
    items: List<ExportAccountItem>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isNotEmpty()) {
        ListGroup(
            items = items.withIndex().toList(),
            itemKey = { indexed -> indexed.value.id },
            modifier = modifier,
        ) { indexed ->
            val item = indexed.value
            TickBoxRow(
                isChecked = item.isTicked,
                onClick = { onItemClick(item.id) },
                modifier = Modifier.testTag(
                    ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, indexed.index),
                ),
            ) {
                Avatar(
                    initial = item.initial,
                    size = Dimens.controlMedium,
                )
                ChooseItemTexts(item = item)
            }
        }
    }
}

@Composable
internal fun UnavailableSection(
    items: List<ExportAccountItem>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space2)) {
        FlatbirdText(
            text = stringResource(Res.string.export_choose_unavailable_heading),
            modifier = Modifier.testTag(ExportTags.CHOOSE_UNAVAILABLE_HEADING),
            style = FlatbirdTheme.typography.label,
            tone = FlatbirdTone.Secondary,
        )
        FlatbirdText(
            text = stringResource(Res.string.export_choose_unavailable_message),
            modifier = Modifier.testTag(ExportTags.CHOOSE_UNAVAILABLE_MESSAGE),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
        )
        ListGroup(
            items = items.withIndex().toList(),
            itemKey = { indexed -> indexed.value.id },
        ) { indexed ->
            TickBoxRow(
                isChecked = null,
                onClick = {},
                modifier = Modifier.testTag(
                    ExportTags.indexed(ExportTags.CHOOSE_UNAVAILABLE_PREFIX, indexed.index),
                ),
            ) {
                Avatar(
                    initial = indexed.value.initial,
                    size = Dimens.controlMedium,
                )
                ChooseItemTexts(item = indexed.value)
            }
        }
    }
}

@Composable
private fun ChooseItemTexts(
    item: ExportAccountItem,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf)) {
        FlatbirdText(
            text = item.title,
            style = FlatbirdTheme.typography.bodyStrong,
        )
        item.subtitle?.let { subtitle ->
            FlatbirdText(
                text = subtitle,
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
        }
        FlatbirdText(
            text = item.type.text(),
            style = FlatbirdTheme.typography.caption,
            tone = FlatbirdTone.Muted,
        )
    }
}

@Composable
internal fun showLabel(state: ExportChooseState): String =
    if (!state.isShowEnabled) {
        stringResource(Res.string.export_choose_show_empty_label)
    } else {
        val codes = pluralStringResource(
            Res.plurals.export_codes_count,
            state.codeCount,
            state.codeCount,
        )
        when (state.way) {
            ExportWay.TransferCodes -> stringResource(
                Res.string.export_choose_show_label,
                codes,
                pluralStringResource(
                    Res.plurals.export_accounts_count,
                    state.tickedCount,
                    state.tickedCount,
                ),
            )

            ExportWay.SingleCodes -> stringResource(
                Res.string.export_choose_show_single_label,
                codes,
            )
        }
    }
