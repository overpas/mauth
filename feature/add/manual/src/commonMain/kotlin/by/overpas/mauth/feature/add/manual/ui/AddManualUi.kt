package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_additional_properties_title
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualState
import by.overpas.mauth.feature.add.manual.PreviewAddManualComponent
import org.jetbrains.compose.resources.stringResource

internal object Tags {

    private const val SCREEN_PREFIX = "add-manual"

    const val ROOT_CONTAINER = "$SCREEN_PREFIX-root-container"

    // main fields
    const val NAME_FIELD = "$SCREEN_PREFIX-name-field"
    const val ISSUER_FIELD = "$SCREEN_PREFIX-issuer-field"
    const val SECRET_FIELD = "$SCREEN_PREFIX-secret-field"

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
    const val DIGITS_FIELD = "$SCREEN_PREFIX-digits-field"
    const val COUNTER_FIELD = "$SCREEN_PREFIX-counter-field"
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
        onAdditionalPropertiesClick = component::onAdditionalPropertiesClick,
        onSelectType = component::onSelectType,
        onSelectHashingAlgorithm = component::onSelectHashingAlgorithm,
        onPeriodChange = component::onPeriodChanged,
        onCounterChange = component::onCounterChanged,
        onDigitsChange = component::onDigitsChanged,
        modifier = modifier,
    )
}

@Composable
private fun AddManualContent(
    state: AddManualState,
    onNameChange: (String) -> Unit,
    onIssuerChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onAdditionalPropertiesClick: () -> Unit,
    onSelectType: (OtpType) -> Unit,
    onSelectHashingAlgorithm: (HashingAlgorithm) -> Unit,
    onPeriodChange: (Long) -> Unit,
    onCounterChange: (Int) -> Unit,
    onDigitsChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.testTag(Tags.ROOT_CONTAINER),
    ) {
        TextField(
            value = state.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth()
                .testTag(Tags.NAME_FIELD),
        )
        TextField(
            value = state.issuer,
            onValueChange = onIssuerChange,
            modifier = Modifier.fillMaxWidth()
                .testTag(Tags.ISSUER_FIELD),
        )
        TextField(
            value = state.secret,
            onValueChange = onSecretChange,
            visualTransformation = PasswordVisualTransformation('*'),
            modifier = Modifier.fillMaxWidth()
                .testTag(Tags.SECRET_FIELD),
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
                    modifier = Modifier.fillMaxWidth()
                        .testTag(Tags.TYPE_FIELD),
                )
                HashingAlgorithmField(
                    selectedItem = state.hashingAlgorithm,
                    onSelectItem = onSelectHashingAlgorithm,
                    modifier = Modifier.fillMaxWidth()
                        .testTag(Tags.HASHING_ALGORITHM_FIELD),
                )
                TextField(
                    value = state.digits.toString(),
                    onValueChange = { digits -> digits.toIntOrNull()?.let(onDigitsChange) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                        .testTag(Tags.DIGITS_FIELD),
                )
                when (state.type) {
                    OtpType.HOTP -> {
                        TextField(
                            value = state.counter.toString(),
                            onValueChange = { counter -> counter.toIntOrNull()?.let(onCounterChange) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                                .testTag(Tags.COUNTER_FIELD),
                        )
                    }

                    OtpType.TOTP -> {
                        TextField(
                            value = state.period.toString(),
                            onValueChange = { period -> period.toLongOrNull()?.let(onPeriodChange) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                                .testTag(Tags.PERIOD_FIELD),
                        )
                    }
                }
            }
        }
    }
}
