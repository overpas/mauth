package by.overpas.mauth.feature.edit.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import by.overpas.mauth.core.design.ui.Callout
import by.overpas.mauth.core.design.ui.FlatbirdTextField
import by.overpas.mauth.core.design.ui.FlatbirdTextFieldKind
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_issuer_hint
import by.overpas.mauth.core.strings.add_manual_issuer_label
import by.overpas.mauth.core.strings.add_manual_issuer_placeholder
import by.overpas.mauth.core.strings.add_manual_name_error_empty_message
import by.overpas.mauth.core.strings.add_manual_name_hint
import by.overpas.mauth.core.strings.add_manual_name_label
import by.overpas.mauth.core.strings.add_manual_name_placeholder
import by.overpas.mauth.core.strings.add_manual_note_label
import by.overpas.mauth.core.strings.add_manual_note_placeholder
import by.overpas.mauth.core.strings.add_manual_notice_store_error
import by.overpas.mauth.core.strings.add_manual_notice_title
import by.overpas.mauth.core.strings.add_manual_notice_tone_description
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
internal fun SaveErrorCallout(
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
) {
    Callout(
        isVisible = isVisible,
        title = stringResource(Res.string.add_manual_notice_title),
        body = stringResource(Res.string.add_manual_notice_store_error),
        toneDescription = stringResource(Res.string.add_manual_notice_tone_description),
        titleTag = EditAccountTags.BANNER_TITLE,
        bodyTag = EditAccountTags.BANNER_BODY,
        modifier = modifier.testTag(EditAccountTags.BANNER),
    )
}

@Preview
@Composable
internal fun NameField(
    modifier: Modifier = Modifier,
    value: String = "name",
    isErrorShown: Boolean = false,
    onValueChange: (String) -> Unit = {},
) {
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_name_label),
        fieldTag = EditAccountTags.NAME_FIELD,
        errorTag = EditAccountTags.NAME_FIELD_ERROR,
        modifier = modifier,
        placeholder = stringResource(Res.string.add_manual_name_placeholder),
        hint = stringResource(Res.string.add_manual_name_hint),
        error = if (isErrorShown) {
            stringResource(Res.string.add_manual_name_error_empty_message)
        } else {
            null
        },
    )
}

@Preview
@Composable
internal fun IssuerField(
    modifier: Modifier = Modifier,
    value: String = "issuer",
    onValueChange: (String) -> Unit = {},
) {
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_issuer_label),
        fieldTag = EditAccountTags.ISSUER_FIELD,
        modifier = modifier,
        placeholder = stringResource(Res.string.add_manual_issuer_placeholder),
        hint = stringResource(Res.string.add_manual_issuer_hint),
    )
}

@Preview
@Composable
internal fun NoteField(
    modifier: Modifier = Modifier,
    value: String = "note",
    onValueChange: (String) -> Unit = {},
) {
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_note_label),
        fieldTag = EditAccountTags.NOTE_FIELD,
        modifier = modifier,
        kind = FlatbirdTextFieldKind.Multiline(),
        placeholder = stringResource(Res.string.add_manual_note_placeholder),
    )
}
