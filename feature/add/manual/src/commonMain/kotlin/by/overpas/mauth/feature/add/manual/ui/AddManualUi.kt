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

internal object Tags {

    private const val SCREEN_PREFIX = "add-manual"

    const val ROOT_CONTAINER = "$SCREEN_PREFIX-root-container"

    // main fields
    const val NAME_FIELD = "$SCREEN_PREFIX-name-field"
    const val NAME_FIELD_ERROR = "$SCREEN_PREFIX-name-field-error"
    const val ISSUER_FIELD = "$SCREEN_PREFIX-issuer-field"
    const val SECRET_FIELD = "$SCREEN_PREFIX-secret-field"
    const val SECRET_FIELD_ERROR = "$SCREEN_PREFIX-secret-field-error"
    const val NOTE_FIELD = "$SCREEN_PREFIX-note-field"

    const val ADDITIONAL_PROPERTIES_LABEL = "$SCREEN_PREFIX-additional-properties-label"
    const val ADDITIONAL_PROPERTIES_CONTAINER = "$SCREEN_PREFIX-additional-properties-container"

    // additional fields
    const val TYPE_FIELD = "$SCREEN_PREFIX-type-field"
    const val TYPE_MENU = "$SCREEN_PREFIX-type-menu"

    fun typeMenuItem(type: OtpType) = "$SCREEN_PREFIX-type-menu-item-${type.name}"

    const val HASHING_ALGORITHM_FIELD = "$SCREEN_PREFIX-hashing-algorithm-field"
    const val HASHING_ALGORITHM_MENU = "$SCREEN_PREFIX-hashing-algorithm-menu"

    fun hashingAlgorithmMenuItem(hashingAlgorithm: HashingAlgorithm) =
        "$SCREEN_PREFIX-hashing-algorithm-menu-item-${hashingAlgorithm.name}"

    const val PERIOD_FIELD = "$SCREEN_PREFIX-period-field"
    const val PERIOD_MENU = "$SCREEN_PREFIX-period-menu"

    fun periodMenuItem(period: Duration) = "$SCREEN_PREFIX-period-menu-item-${period.inWholeSeconds}"

    const val COUNTER_FIELD = "$SCREEN_PREFIX-counter-field"
    const val COUNTER_FIELD_ERROR = "$SCREEN_PREFIX-counter-field-error"

    const val DIGITS_FIELD = "$SCREEN_PREFIX-digits-field"
    const val DIGITS_MENU = "$SCREEN_PREFIX-digits-menu"

    fun digitsMenuItem(digits: Int) = "$SCREEN_PREFIX-digits-menu-item-$digits"

    const val SAVE_BUTTON = "$SCREEN_PREFIX-save-button"
}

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
        // With the additional properties expanded the fields are taller than a phone screen, so the
        // last of them is only reachable by scrolling.
        modifier = modifier.verticalScroll(rememberScrollState())
            .testTag(Tags.ROOT_CONTAINER),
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
                .testTag(Tags.ISSUER_FIELD),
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
                .testTag(Tags.NOTE_FIELD),
        )
        TextButton(
            onClick = onAdditionalPropertiesClick,
            modifier = Modifier.testTag(Tags.ADDITIONAL_PROPERTIES_LABEL),
        ) {
            Text(text = stringResource(Res.string.add_manual_additional_properties_title))
        }
        if (state.showAdditionalProperties) {
            Column(
                modifier = Modifier.fillMaxWidth().testTag(Tags.ADDITIONAL_PROPERTIES_CONTAINER),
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
            enabled = state.canSave,
            modifier = Modifier.testTag(Tags.SAVE_BUTTON),
        ) {
            Text(text = stringResource(Res.string.add_manual_save_button_label))
        }
    }
}
