package by.overpas.mauth.feature.export.ui.pick

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_chevron_right
import by.overpas.mauth.core.design.ic_folder
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.ChoiceRow
import by.overpas.mauth.core.design.ui.FlatbirdIcon
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_pick_codes_description
import by.overpas.mauth.core.strings.export_pick_codes_title
import by.overpas.mauth.core.strings.export_pick_file_title
import by.overpas.mauth.core.strings.export_pick_heading
import by.overpas.mauth.core.strings.export_pick_later_label
import by.overpas.mauth.core.strings.export_pick_single_title
import by.overpas.mauth.feature.export.ui.ExportTags
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

private enum class ExportWay {

    TransferCodes,
    SingleCodes,
    File,
}

@Composable
internal fun ExportWaysSection(
    onTransferCodesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space2)) {
        FlatbirdText(
            text = stringResource(Res.string.export_pick_heading),
            modifier = Modifier.testTag(ExportTags.PICK_HEADING),
            style = FlatbirdTheme.typography.label,
            tone = FlatbirdTone.Secondary,
        )
        ListGroup(items = ExportWay.entries, itemKey = ExportWay::name) { way ->
            when (way) {
                ExportWay.TransferCodes -> ChoiceRow(
                    icon = DesignRes.drawable.ic_qr_code,
                    title = stringResource(Res.string.export_pick_codes_title),
                    description = stringResource(Res.string.export_pick_codes_description),
                    modifier = Modifier.testTag(ExportTags.PICK_CODES_ITEM),
                    onClick = onTransferCodesClick,
                ) {
                    FlatbirdIcon(icon = DesignRes.drawable.ic_chevron_right)
                }

                ExportWay.SingleCodes -> LaterRow(
                    icon = DesignRes.drawable.ic_qr_code,
                    title = stringResource(Res.string.export_pick_single_title),
                    rowTag = ExportTags.PICK_SINGLE_ITEM,
                    laterTag = ExportTags.PICK_SINGLE_LATER,
                )

                ExportWay.File -> LaterRow(
                    icon = DesignRes.drawable.ic_folder,
                    title = stringResource(Res.string.export_pick_file_title),
                    rowTag = ExportTags.PICK_FILE_ITEM,
                    laterTag = ExportTags.PICK_FILE_LATER,
                )
            }
        }
    }
}

@Composable
private fun LaterRow(
    icon: DrawableResource,
    title: String,
    rowTag: String,
    laterTag: String,
) {
    ChoiceRow(
        icon = icon,
        title = title,
        description = null,
        modifier = Modifier.testTag(rowTag),
    ) {
        FlatbirdText(
            text = stringResource(Res.string.export_pick_later_label),
            modifier = Modifier.testTag(laterTag),
            style = FlatbirdTheme.typography.caption,
            tone = FlatbirdTone.Muted,
        )
    }
}
