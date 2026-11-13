package by.overpas.mauth.feature.add.importing.ui.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.ic_close
import by.overpas.mauth.core.design.ic_torch
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.CodeProgress
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdIconButton
import by.overpas.mauth.core.design.ui.FlatbirdIconButtonSize
import by.overpas.mauth.core.design.ui.FlatbirdIconButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_scanner_close_description
import by.overpas.mauth.core.strings.import_scanner_progress_accounts
import by.overpas.mauth.core.strings.import_scanner_progress_title
import by.overpas.mauth.core.strings.import_scanner_stop_label
import by.overpas.mauth.core.strings.import_scanner_title
import by.overpas.mauth.core.strings.import_scanner_torch_description
import by.overpas.mauth.feature.add.importing.ImportScannerState
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun ScannerTopBar(
    isTorchAvailable: Boolean,
    isTorchOn: Boolean,
    onCloseClick: () -> Unit,
    onTorchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .height(Dimens.topBar)
            .padding(horizontal = Dimens.space2),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIconButton(
            icon = DesignRes.drawable.ic_close,
            contentDescription = stringResource(Res.string.import_scanner_close_description),
            onClick = onCloseClick,
            modifier = Modifier.testTag(ImportTags.SCANNER_CLOSE_BUTTON),
            size = FlatbirdIconButtonSize.Large,
        )
        FlatbirdText(
            text = stringResource(Res.string.import_scanner_title),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
                .testTag(ImportTags.SCANNER_TITLE),
            style = FlatbirdTheme.typography.title2,
        )
        if (isTorchAvailable) {
            FlatbirdIconButton(
                icon = DesignRes.drawable.ic_torch,
                contentDescription = stringResource(Res.string.import_scanner_torch_description),
                onClick = onTorchClick,
                modifier = Modifier.testTag(ImportTags.SCANNER_TORCH_BUTTON),
                size = FlatbirdIconButtonSize.Large,
                variant = FlatbirdIconButtonVariant.Secondary,
                isActive = isTorchOn,
            )
        }
    }
}

@Composable
internal fun ScannerProgressPanel(
    state: ImportScannerState,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(
        Res.string.import_scanner_progress_title,
        state.readMarks.count { isRead -> isRead },
        state.readMarks.size,
    )
    BottomActionBar(modifier = modifier) {
        CodeProgress(
            marks = state.readMarks,
            description = title,
            markTag = ImportTags::progressMark,
        )
        Column(
            modifier = Modifier.padding(top = Dimens.space3, bottom = Dimens.space3),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf),
        ) {
            FlatbirdText(
                text = title,
                modifier = Modifier.testTag(ImportTags.SCANNER_PROGRESS_TITLE),
                style = FlatbirdTheme.typography.title3,
            )
            FlatbirdText(
                text = pluralStringResource(
                    Res.plurals.import_scanner_progress_accounts,
                    state.accountsFound,
                    state.accountsFound,
                ),
                modifier = Modifier.testTag(ImportTags.SCANNER_PROGRESS_ACCOUNTS),
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
        }
        FlatbirdButton(
            text = stringResource(Res.string.import_scanner_stop_label),
            onClick = onStopClick,
            modifier = Modifier.testTag(ImportTags.SCANNER_STOP_BUTTON),
            variant = FlatbirdButtonVariant.Secondary,
        )
    }
}
