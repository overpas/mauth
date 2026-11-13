package by.overpas.mauth.feature.add.importing.ui.review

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
import by.overpas.mauth.core.strings.import_review_heading
import by.overpas.mauth.core.strings.import_review_intro
import by.overpas.mauth.core.strings.import_review_tick_all_label
import by.overpas.mauth.core.strings.import_review_ticked_line
import by.overpas.mauth.core.strings.import_review_untick_all_label
import by.overpas.mauth.feature.add.importing.ImportReviewItem
import by.overpas.mauth.feature.add.importing.ImportReviewState
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import by.overpas.mauth.feature.add.importing.ui.text
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReviewHeader(
    state: ImportReviewState,
    onTickAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space2)) {
        FlatbirdText(
            text = pluralStringResource(
                Res.plurals.import_review_heading,
                state.foundCount,
                state.foundCount,
            ),
            modifier = Modifier
                .padding(top = Dimens.space2)
                .testTag(ImportTags.REVIEW_HEADING),
            style = FlatbirdTheme.typography.title3,
        )
        FlatbirdText(
            text = stringResource(Res.string.import_review_intro),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlatbirdText(
                text = stringResource(
                    Res.string.import_review_ticked_line,
                    state.tickedCount,
                    state.items.size,
                ),
                modifier = Modifier.testTag(ImportTags.REVIEW_TICKED_LINE),
                style = FlatbirdTheme.typography.label,
            )
            TextAction(
                text = if (state.isTickAllShown) {
                    stringResource(Res.string.import_review_tick_all_label)
                } else {
                    stringResource(Res.string.import_review_untick_all_label)
                },
                onClick = onTickAllClick,
                modifier = Modifier.testTag(ImportTags.REVIEW_TICK_ALL_BUTTON),
            )
        }
    }
}

@Composable
internal fun ReviewSection(
    heading: String,
    items: List<ImportReviewItem>,
    section: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.space2)) {
        FlatbirdText(
            text = heading,
            style = FlatbirdTheme.typography.label,
            tone = FlatbirdTone.Secondary,
        )
        ReviewGroup(
            items = items,
            section = section,
            isTickable = false,
            onItemClick = {},
            supportingText = supportingText,
        )
    }
}

@Composable
internal fun ReviewGroup(
    items: List<ImportReviewItem>,
    section: String,
    isTickable: Boolean,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    if (items.isNotEmpty()) {
        ListGroup(items = items, itemKey = ImportReviewItem::key, modifier = modifier) { item ->
            TickBoxRow(
                isChecked = if (isTickable) item.isTicked else null,
                onClick = { onItemClick(item.key) },
                modifier = Modifier.testTag(ImportTags.reviewItem(section, item.key)),
            ) {
                Avatar(
                    initial = (item.issuer ?: item.name).orEmpty().take(1).uppercase(),
                    size = Dimens.controlMedium,
                )
                ReviewItemTexts(item = item, supportingText = supportingText)
            }
        }
    }
}

@Composable
internal fun ReviewItemTexts(
    item: ImportReviewItem,
    supportingText: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf)) {
        item.issuer?.let { issuer ->
            FlatbirdText(
                text = issuer,
                style = FlatbirdTheme.typography.bodyStrong,
            )
        }
        item.name?.let { name ->
            FlatbirdText(
                text = name,
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
        }
        item.type?.let { type ->
            FlatbirdText(
                text = type.text(),
                style = FlatbirdTheme.typography.caption,
                tone = FlatbirdTone.Muted,
            )
        }
        supportingText?.let { text ->
            FlatbirdText(
                text = text,
                style = FlatbirdTheme.typography.caption,
                tone = FlatbirdTone.Muted,
            )
        }
    }
}
