package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_additional_properties_title
import by.overpas.mauth.core.strings.add_manual_save_button_label
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualState
import by.overpas.mauth.feature.add.manual.PreviewAddManualComponent
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

private const val NOTE_MAX_LINES = 3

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
        onNoteChange = component::onNoteChanged,
        onAdditionalPropertiesClick = component::onAdditionalPropertiesClick,
        onSelectType = component::onSelectType,
        onSelectHashingAlgorithm = component::onSelectHashingAlgorithm,
        onPeriodChange = component::onPeriodChanged,
        onCounterChange = component::onCounterChanged,
        onDigitsChange = component::onDigitsChanged,
        onSaveClick = component::onSaveClick,
        modifier = modifier,
    )
}

@Composable
private fun AddManualContent(
    state: AddManualState,
    onNameChange: (String) -> Unit,
    onIssuerChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onAdditionalPropertiesClick: () -> Unit,
    onSelectType: (OtpType) -> Unit,
    onSelectHashingAlgorithm: (HashingAlgorithm) -> Unit,
    onPeriodChange: (Duration) -> Unit,
    onCounterChange: (Long?) -> Unit,
    onDigitsChange: (Int) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState())
            .testTag(AddManualTags.ROOT_CONTAINER),
    ) {
        NameField(
            value = state.name,
            error = state.nameError,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
        )
        TextField(
            value = state.issuer,
            onValueChange = onIssuerChange,
            modifier = Modifier.fillMaxWidth()
                .testTag(AddManualTags.ISSUER_FIELD),
        )
        SecretField(
            value = state.secret,
            error = state.secretError,
            onValueChange = onSecretChange,
            modifier = Modifier.fillMaxWidth(),
        )
        TextField(
            value = state.note,
            onValueChange = onNoteChange,
            maxLines = NOTE_MAX_LINES,
            modifier = Modifier.fillMaxWidth()
                .testTag(AddManualTags.NOTE_FIELD),
        )
        TextButton(
            onClick = onAdditionalPropertiesClick,
            modifier = Modifier.testTag(AddManualTags.ADDITIONAL_PROPERTIES_LABEL),
        ) {
            Text(text = stringResource(Res.string.add_manual_additional_properties_title))
        }
        if (state.areAdditionalPropertiesShown) {
            Column(
                modifier = Modifier.fillMaxWidth().testTag(AddManualTags.ADDITIONAL_PROPERTIES_CONTAINER),
            ) {
                TypeField(
                    selectedItem = state.type,
                    onSelectItem = onSelectType,
                    modifier = Modifier.fillMaxWidth(),
                )
                HashingAlgorithmField(
                    selectedItem = state.hashingAlgorithm,
                    onSelectItem = onSelectHashingAlgorithm,
                    modifier = Modifier.fillMaxWidth(),
                )
                DigitsField(
                    selectedItem = state.digits,
                    onSelectItem = onDigitsChange,
                    modifier = Modifier.fillMaxWidth(),
                )
                when (state.type) {
                    OtpType.HOTP -> {
                        CounterField(
                            value = state.counter,
                            error = state.counterError,
                            onValueChange = onCounterChange,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    OtpType.TOTP -> {
                        PeriodField(
                            selectedItem = state.period,
                            onSelectItem = onPeriodChange,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        Button(
            onClick = onSaveClick,
            enabled = state.isSaveEnabled,
            modifier = Modifier.testTag(AddManualTags.SAVE_BUTTON),
        ) {
            Text(text = stringResource(Res.string.add_manual_save_button_label))
        }
    }
}
