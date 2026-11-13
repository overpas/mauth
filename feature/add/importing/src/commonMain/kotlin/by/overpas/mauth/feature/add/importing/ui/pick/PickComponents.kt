package by.overpas.mauth.feature.add.importing.ui.pick

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import by.overpas.mauth.core.design.ic_chevron_right
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Avatar
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdIcon
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_pick_from_heading
import by.overpas.mauth.core.strings.import_pick_google_description
import by.overpas.mauth.core.strings.import_pick_google_initial
import by.overpas.mauth.core.strings.import_pick_google_title
import by.overpas.mauth.core.strings.import_pick_manual_label
import by.overpas.mauth.core.strings.import_pick_other_description
import by.overpas.mauth.core.strings.import_pick_other_heading
import by.overpas.mauth.core.strings.import_pick_scan_label
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun ImportSourceSection(
    onGoogleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space2)) {
        FlatbirdText(
            text = stringResource(Res.string.import_pick_from_heading),
            style = FlatbirdTheme.typography.label,
            tone = FlatbirdTone.Secondary,
        )
        ListGroup(items = listOf(Unit), itemKey = { it }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = Dimens.space20 - Dimens.space2)
                    .clickable(role = Role.Button, onClick = onGoogleClick)
                    .padding(
                        start = Dimens.space4,
                        end = Dimens.space3,
                        top = Dimens.space3,
                        bottom = Dimens.space3,
                    )
                    .testTag(ImportTags.PICK_GOOGLE_ITEM),
                horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(
                    initial = stringResource(Res.string.import_pick_google_initial),
                    size = Dimens.controlMedium,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf),
                ) {
                    FlatbirdText(
                        text = stringResource(Res.string.import_pick_google_title),
                        style = FlatbirdTheme.typography.bodyStrong,
                    )
                    FlatbirdText(
                        text = stringResource(Res.string.import_pick_google_description),
                        style = FlatbirdTheme.typography.bodySmall,
                        tone = FlatbirdTone.Secondary,
                    )
                }
                FlatbirdIcon(icon = DesignRes.drawable.ic_chevron_right)
            }
        }
    }
}

@Composable
internal fun OtherAppSection(
    onScanQrClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space2)) {
        FlatbirdText(
            text = stringResource(Res.string.import_pick_other_heading),
            style = FlatbirdTheme.typography.label,
            tone = FlatbirdTone.Secondary,
        )
        FlatbirdText(
            text = stringResource(Res.string.import_pick_other_description),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
        )
        Row(
            modifier = Modifier.padding(top = Dimens.space1),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        ) {
            FlatbirdButton(
                text = stringResource(Res.string.import_pick_scan_label),
                onClick = onScanQrClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag(ImportTags.PICK_SCAN_QR_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
                icon = DesignRes.drawable.ic_qr_code,
            )
            FlatbirdButton(
                text = stringResource(Res.string.import_pick_manual_label),
                onClick = onEnterManuallyClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag(ImportTags.PICK_ENTER_MANUALLY_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
                icon = DesignRes.drawable.ic_key,
            )
        }
    }
}
