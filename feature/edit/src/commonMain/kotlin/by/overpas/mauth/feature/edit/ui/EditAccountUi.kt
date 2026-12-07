package by.overpas.mauth.feature.edit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.FlatbirdTopBar
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_back_description
import by.overpas.mauth.core.strings.edit_account_intro
import by.overpas.mauth.core.strings.edit_account_save_button_label
import by.overpas.mauth.core.strings.edit_account_title
import by.overpas.mauth.feature.edit.EditAccountComponent
import by.overpas.mauth.feature.edit.EditAccountState
import by.overpas.mauth.feature.edit.PreviewEditAccountComponent
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
fun EditAccountUi(
    modifier: Modifier = Modifier,
    component: EditAccountComponent = PreviewEditAccountComponent(),
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        EditAccountActions(
            onBackClick = component::onBackClick,
            onSaveClick = component::onSaveClick,
            fields = EditAccountFieldsActions(
                onNameChange = component::onNameChanged,
                onIssuerChange = component::onIssuerChanged,
                onNoteChange = component::onNoteChanged,
            ),
        )
    }
    EditAccountContent(
        state = state,
        actions = actions,
        modifier = modifier,
    )
}

@Composable
private fun EditAccountContent(
    state: EditAccountState,
    actions: EditAccountActions,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val saveErrorId = state.saveErrorId
    LaunchedEffect(saveErrorId) {
        if (saveErrorId != null) {
            scrollState.animateScrollTo(0)
        }
    }
    FlatbirdScreen(modifier = modifier) {
        FlatbirdTopBar(
            title = stringResource(Res.string.edit_account_title),
            backDescription = stringResource(Res.string.add_manual_back_description),
            onBackClick = actions.onBackClick,
            backTag = EditAccountTags.BACK_BUTTON,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .testTag(EditAccountTags.ROOT_CONTAINER),
        ) {
            FlatbirdText(
                text = stringResource(Res.string.edit_account_intro),
                modifier = Modifier.padding(
                    start = Dimens.space4,
                    top = Dimens.space2,
                    end = Dimens.space4,
                    bottom = Dimens.space6,
                ),
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space8),
                verticalArrangement = Arrangement.spacedBy(Dimens.space5),
            ) {
                SaveErrorCallout(isVisible = saveErrorId != null)
                NameField(
                    value = state.name,
                    isErrorShown = state.isNameErrorShown,
                    onValueChange = actions.fields.onNameChange,
                )
                IssuerField(value = state.issuer, onValueChange = actions.fields.onIssuerChange)
                NoteField(value = state.note, onValueChange = actions.fields.onNoteChange)
            }
        }
        BottomActionBar {
            FlatbirdButton(
                text = stringResource(Res.string.edit_account_save_button_label),
                onClick = actions.onSaveClick,
                modifier = Modifier.testTag(EditAccountTags.SAVE_BUTTON),
                enabled = state.isSaveEnabled,
            )
        }
    }
}
