package by.overpas.mauth.feature.export.ui.warning

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_accounts_count
import by.overpas.mauth.core.strings.export_warning_cancel_label
import by.overpas.mauth.core.strings.export_warning_confirm_label
import by.overpas.mauth.core.strings.export_warning_message
import by.overpas.mauth.core.strings.export_warning_title
import by.overpas.mauth.feature.export.ui.ExportTags
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExportWarningContent(
    accountCount: Int,
    actions: ExportWarningActions,
    modifier: Modifier = Modifier,
) {
    ConfirmationSheet(
        title = stringResource(Res.string.export_warning_title),
        onDismissRequest = actions.onCancelClick,
        actions = {
            FlatbirdButton(
                text = stringResource(Res.string.export_warning_confirm_label),
                onClick = actions.onConfirmClick,
                modifier = Modifier.testTag(ExportTags.WARNING_CONFIRM_BUTTON),
            )
            FlatbirdButton(
                text = stringResource(Res.string.export_warning_cancel_label),
                onClick = actions.onCancelClick,
                modifier = Modifier.testTag(ExportTags.WARNING_CANCEL_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
        },
        modifier = modifier,
        titleTag = ExportTags.WARNING_TITLE,
    ) {
        FlatbirdText(
            text = stringResource(
                Res.string.export_warning_message,
                pluralStringResource(Res.plurals.export_accounts_count, accountCount, accountCount),
            ),
            modifier = Modifier.testTag(ExportTags.WARNING_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
    }
}
