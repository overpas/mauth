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
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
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
import kotlin.time.Duration

@Preview
@Composable
fun AddManualUi(
    modifier: Modifier = Modifier,
    component: AddManualComponent = PreviewAddManualComponent(),
) {
    val state by component.state.collectAsStateWithLifecycle()
    AddManualContent(
        state = state,
        onNameChange = component::onNameChanged,
        onIssuerChange = component::onIssuerChanged,
        onSecretChange = component::onSecretChanged,
        onSecretRevealClick = component::onSecretRevealClick,
        onNoteChange = component::onNoteChanged,
        onAdditionalPropertiesClick = component::onAdditionalPropertiesClick,
        onSelectType = component::onSelectType,
        onSelectHashingAlgorithm = component::onSelectHashingAlgorithm,
        onPeriodChange = component::onPeriodChanged,
        onCounterChange = component::onCounterChanged,
        onDigitsChange = component::onDigitsChanged,
        onSaveClick = component::onSaveClick,
        onBackClick = component::onBackClick,
        modifier = modifier,
    )
}

@Composable
private fun AddManualContent(
    state: AddManualState,
    onNameChange: (String) -> Unit,
    onIssuerChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onSecretRevealClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    onAdditionalPropertiesClick: () -> Unit,
    onSelectType: (OtpType) -> Unit,
    onSelectHashingAlgorithm: (HashingAlgorithm) -> Unit,
    onPeriodChange: (Duration) -> Unit,
    onCounterChange: (Long) -> Unit,
    onDigitsChange: (Int) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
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
            onBackClick = onBackClick,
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
                if (saveErrorId != null) {
                    SaveErrorCallout()
                }
                NameField(value = state.name, error = state.nameError, onValueChange = onNameChange)
                IssuerField(value = state.issuer, onValueChange = onIssuerChange)
                SecretField(
                    value = state.secret,
                    error = state.secretError,
                    isRevealed = state.isSecretRevealed,
                    onValueChange = onSecretChange,
                    onRevealClick = onSecretRevealClick,
                )
                NoteField(value = state.note, onValueChange = onNoteChange)
                AdditionalPropertiesSection(
                    state = state,
                    onToggle = onAdditionalPropertiesClick,
                    onSelectType = onSelectType,
                    onSelectHashingAlgorithm = onSelectHashingAlgorithm,
                    onPeriodChange = onPeriodChange,
                    onCounterChange = onCounterChange,
                    onDigitsChange = onDigitsChange,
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
                onClick = onSaveClick,
                modifier = Modifier.testTag(AddManualTags.SAVE_BUTTON),
                enabled = state.isSaveEnabled,
            )
        }
    }
}
