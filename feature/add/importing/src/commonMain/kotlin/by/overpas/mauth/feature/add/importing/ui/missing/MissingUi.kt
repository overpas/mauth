package by.overpas.mauth.feature.add.importing.ui.missing

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.CodeProgress
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdSheet
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.TextAction
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_missing_cancel_label
import by.overpas.mauth.core.strings.import_missing_message
import by.overpas.mauth.core.strings.import_missing_review_label
import by.overpas.mauth.core.strings.import_missing_scan_label
import by.overpas.mauth.core.strings.import_missing_title
import by.overpas.mauth.core.strings.import_scanner_progress_title
import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.importing.ImportScannerState
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ImportMissingCodesUi(
    component: ImportScannerComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        MissingCodesActions(
            onScanClick = component::onScanMissingClick,
            onReviewClick = component::onReviewFoundClick,
            onCancelClick = component::onCancelClick,
        )
    }
    if (state.isMissingCodesShown) {
        MissingCodesSheet(
            scanner = state,
            actions = actions,
            modifier = modifier,
        )
    }
}

@Composable
internal fun MissingCodesSheet(
    scanner: ImportScannerState,
    actions: MissingCodesActions,
    modifier: Modifier = Modifier,
) {
    val missingCount = scanner.missingNumbers.size
    FlatbirdSheet(
        title = pluralStringResource(Res.plurals.import_missing_title, missingCount, missingCount),
        onDismissRequest = actions.onScanClick,
        modifier = modifier,
        actions = {
            FlatbirdButton(
                text = stringResource(
                    Res.string.import_missing_scan_label,
                    scanner.missingNumbers.firstOrNull() ?: 0,
                ),
                onClick = actions.onScanClick,
                modifier = Modifier.testTag(ImportTags.MISSING_SCAN_BUTTON),
            )
            FlatbirdButton(
                text = stringResource(
                    Res.string.import_missing_review_label,
                    scanner.accountsFound,
                ),
                onClick = actions.onReviewClick,
                modifier = Modifier.testTag(ImportTags.MISSING_REVIEW_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
            TextAction(
                text = stringResource(Res.string.import_missing_cancel_label),
                onClick = actions.onCancelClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(ImportTags.MISSING_CANCEL_BUTTON),
            )
        },
        titleTag = ImportTags.MISSING_TITLE,
    ) {
        val total = scanner.readMarks.size
        FlatbirdText(
            text = pluralStringResource(
                Res.plurals.import_missing_message,
                missingCount,
                total,
                total - missingCount,
                scanner.accountsFound,
                scanner.missingNumbers.joinToString(),
            ),
            modifier = Modifier.testTag(ImportTags.MISSING_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
        CodeProgress(
            marks = scanner.readMarks,
            description = stringResource(
                Res.string.import_scanner_progress_title,
                total - missingCount,
                total,
            ),
            markTag = ImportTags::progressMark,
            modifier = Modifier.padding(top = Dimens.space4),
        )
    }
}
