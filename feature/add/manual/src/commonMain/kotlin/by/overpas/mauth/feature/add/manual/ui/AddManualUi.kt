package by.overpas.mauth.feature.add.manual.ui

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
import androidx.compose.ui.text.style.TextAlign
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
import by.overpas.mauth.core.strings.add_manual_intro
import by.overpas.mauth.core.strings.add_manual_save_button_label
import by.overpas.mauth.core.strings.add_manual_save_hint
import by.overpas.mauth.core.strings.add_manual_title
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualState
import by.overpas.mauth.feature.add.manual.PreviewAddManualComponent
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
fun AddManualUi(
    modifier: Modifier = Modifier,
    component: AddManualComponent = PreviewAddManualComponent(),
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        AddManualActions(
            onBackClick = component::onBackClick,
            onSaveClick = component::onSaveClick,
            fields = AddManualFieldsActions(
                onNameChange = component::onNameChanged,
                onIssuerChange = component::onIssuerChanged,
                onSecretChange = component::onSecretChanged,
                onSecretRevealClick = component::onSecretRevealClick,
                onNoteChange = component::onNoteChanged,
            ),
            additionalProperties = AdditionalPropertiesActions(
                onToggle = component::onAdditionalPropertiesClick,
                onSelectType = component::onSelectType,
                onSelectHashingAlgorithm = component::onSelectHashingAlgorithm,
                onPeriodChange = component::onPeriodChanged,
                onCounterChange = component::onCounterChanged,
                onDigitsChange = component::onDigitsChanged,
            ),
        )
    }
    AddManualContent(
        state = state,
        actions = actions,
        modifier = modifier,
    )
}

@Composable
private fun AddManualContent(
    state: AddManualState,
    actions: AddManualActions,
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
            title = stringResource(Res.string.add_manual_title),
            backDescription = stringResource(Res.string.add_manual_back_description),
            onBackClick = actions.onBackClick,
            backTag = AddManualTags.BACK_BUTTON,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .testTag(AddManualTags.ROOT_CONTAINER),
        ) {
            FlatbirdText(
                text = stringResource(Res.string.add_manual_intro),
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
                    error = state.nameError,
                    onValueChange = actions.fields.onNameChange,
                )
                IssuerField(value = state.issuer, onValueChange = actions.fields.onIssuerChange)
                SecretField(
                    value = state.secret,
                    error = state.secretError,
                    isRevealed = state.isSecretRevealed,
                    onValueChange = actions.fields.onSecretChange,
                    onRevealClick = actions.fields.onSecretRevealClick,
                )
                NoteField(value = state.note, onValueChange = actions.fields.onNoteChange)
                AdditionalPropertiesSection(
                    state = state,
                    actions = actions.additionalProperties,
                )
            }
        }
        BottomActionBar {
            if (state.isSaveHintShown) {
                FlatbirdText(
                    text = stringResource(Res.string.add_manual_save_hint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Dimens.space2)
                        .testTag(AddManualTags.SAVE_HINT),
                    style = FlatbirdTheme.typography.bodySmall,
                    tone = FlatbirdTone.Secondary,
                    textAlign = TextAlign.Center,
                )
            }
            FlatbirdButton(
                text = stringResource(Res.string.add_manual_save_button_label),
                onClick = actions.onSaveClick,
                modifier = Modifier.testTag(AddManualTags.SAVE_BUTTON),
                enabled = state.isSaveEnabled,
            )
        }
    }
}
