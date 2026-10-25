package by.overpas.mauth.feature.add.importing.ui.review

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
import by.overpas.mauth.core.design.ui.Banner
import by.overpas.mauth.core.design.ui.BannerTone
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.FlatbirdTopBar
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_review_back_description
import by.overpas.mauth.core.strings.import_review_error_message
import by.overpas.mauth.core.strings.import_review_error_title
import by.overpas.mauth.core.strings.import_review_hint
import by.overpas.mauth.core.strings.import_review_import_label
import by.overpas.mauth.core.strings.import_review_skipped_heading
import by.overpas.mauth.core.strings.import_review_title
import by.overpas.mauth.core.strings.import_review_unsupported_heading
import by.overpas.mauth.core.strings.import_review_unsupported_message
import by.overpas.mauth.core.strings.import_review_warning_description
import by.overpas.mauth.feature.add.importing.ImportReviewState
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ImportReviewContent(
    state: ImportReviewState,
    onBackClick: () -> Unit,
    onTickClick: (Int) -> Unit,
    onTickAllClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier) {
        FlatbirdTopBar(
            title = stringResource(Res.string.import_review_title),
            backDescription = stringResource(Res.string.import_review_back_description),
            onBackClick = onBackClick,
            backTag = ImportTags.REVIEW_BACK_BUTTON,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space6)
                .testTag(ImportTags.REVIEW_ROOT_CONTAINER),
            verticalArrangement = Arrangement.spacedBy(Dimens.space4),
        ) {
            ReviewHeader(
                state = state,
                onTickAllClick = onTickAllClick,
            )
            ReviewGroup(
                items = state.items,
                section = ImportTags.REVIEW_NEW_SECTION,
                isTickable = true,
                onItemClick = onTickClick,
            )
            if (state.skipped.isNotEmpty()) {
                ReviewSection(
                    heading = stringResource(Res.string.import_review_skipped_heading),
                    items = state.skipped,
                    section = ImportTags.REVIEW_SKIPPED_SECTION,
                )
            }
            if (state.unsupported.isNotEmpty()) {
                ReviewSection(
                    heading = stringResource(Res.string.import_review_unsupported_heading),
                    items = state.unsupported,
                    section = ImportTags.REVIEW_UNSUPPORTED_SECTION,
                    supportingText = stringResource(Res.string.import_review_unsupported_message),
                )
            }
        }
        BottomActionBar {
            if (state.hasFailed) {
                Banner(
                    title = stringResource(Res.string.import_review_error_title),
                    message = stringResource(Res.string.import_review_error_message),
                    tone = BannerTone.Warning,
                    toneDescription = stringResource(Res.string.import_review_warning_description),
                    textTag = ImportTags.REVIEW_ERROR,
                    modifier = Modifier.padding(bottom = Dimens.space3),
                )
            }
            if (state.tickedCount == 0) {
                FlatbirdText(
                    text = stringResource(Res.string.import_review_hint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Dimens.space2)
                        .testTag(ImportTags.REVIEW_HINT),
                    style = FlatbirdTheme.typography.bodySmall,
                    tone = FlatbirdTone.Secondary,
                    textAlign = TextAlign.Center,
                )
            }
            FlatbirdButton(
                text = pluralStringResource(
                    Res.plurals.import_review_import_label,
                    state.tickedCount,
                    state.tickedCount,
                ),
                onClick = onImportClick,
                modifier = Modifier.testTag(ImportTags.REVIEW_IMPORT_BUTTON),
                enabled = state.isImportEnabled,
            )
        }
    }
}
