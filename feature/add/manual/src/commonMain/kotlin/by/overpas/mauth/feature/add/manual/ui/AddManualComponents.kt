package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import by.overpas.mauth.core.design.ui.EnumDropdownField
import by.overpas.mauth.core.design.ui.ValidatedTextField
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_counter_error_empty_message
import by.overpas.mauth.core.strings.add_manual_counter_error_out_of_range_message
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha1_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha256_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha512_label
import by.overpas.mauth.core.strings.add_manual_name_error_empty_message
import by.overpas.mauth.core.strings.add_manual_secret_error_empty_message
import by.overpas.mauth.core.strings.add_manual_secret_error_invalid_message
import by.overpas.mauth.core.strings.add_manual_type_hotp_label
import by.overpas.mauth.core.strings.add_manual_type_totp_label
import by.overpas.mauth.feature.add.manual.CounterError
import by.overpas.mauth.feature.add.manual.CounterInput
import by.overpas.mauth.feature.add.manual.CounterInputSanitizer
import by.overpas.mauth.feature.add.manual.CounterValidator
import by.overpas.mauth.feature.add.manual.NameError
import by.overpas.mauth.feature.add.manual.SecretError
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val ALLOWED_DIGITS = (5..9).toList()

private val ALLOWED_PERIODS = listOf(10.seconds, 30.seconds, 60.seconds, 90.seconds)

val OtpType.text: String
    @Composable
    get() =
        when (this) {
            OtpType.HOTP -> stringResource(Res.string.add_manual_type_hotp_label)
            OtpType.TOTP -> stringResource(Res.string.add_manual_type_totp_label)
        }

val HashingAlgorithm.text: String
    @Composable
    get() =
        when (this) {
            HashingAlgorithm.SHA1 -> stringResource(Res.string.add_manual_hashing_algorithm_sha1_label)
            HashingAlgorithm.SHA256 -> stringResource(Res.string.add_manual_hashing_algorithm_sha256_label)
            HashingAlgorithm.SHA512 -> stringResource(Res.string.add_manual_hashing_algorithm_sha512_label)
        }

val SecretError.text: String
    @Composable
    get() =
        when (this) {
            SecretError.Empty -> stringResource(Res.string.add_manual_secret_error_empty_message)
            SecretError.InvalidBase32 -> stringResource(Res.string.add_manual_secret_error_invalid_message)
        }

val NameError.text: String
    @Composable
    get() =
        when (this) {
            NameError.Empty -> stringResource(Res.string.add_manual_name_error_empty_message)
        }

val CounterError.text: String
    @Composable
    get() =
        when (this) {
            CounterError.Empty -> stringResource(Res.string.add_manual_counter_error_empty_message)
            CounterError.OutOfRange -> stringResource(
                Res.string.add_manual_counter_error_out_of_range_message,
                CounterValidator.MIN_COUNTER,
                CounterValidator.MAX_COUNTER,
            )
        }

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun TypeField(
    selectedItem: OtpType = OtpType.TOTP,
    allItems: List<OtpType> = OtpType.entries,
    onSelectItem: (OtpType) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    EnumDropdownField(
        selectedItem = selectedItem,
        allItems = allItems,
        fieldTag = Tags.TYPE_FIELD,
        menuTag = Tags.TYPE_MENU,
        itemTag = Tags::typeMenuItem,
        toText = { it.text },
        onSelectItem = onSelectItem,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun HashingAlgorithmField(
    selectedItem: HashingAlgorithm = HashingAlgorithm.SHA1,
    allItems: List<HashingAlgorithm> = HashingAlgorithm.entries,
    onSelectItem: (HashingAlgorithm) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    EnumDropdownField(
        selectedItem = selectedItem,
        allItems = allItems,
        fieldTag = Tags.HASHING_ALGORITHM_FIELD,
        menuTag = Tags.HASHING_ALGORITHM_MENU,
        itemTag = Tags::hashingAlgorithmMenuItem,
        toText = { it.text },
        onSelectItem = onSelectItem,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun DigitsField(
    selectedItem: Int = 6,
    allItems: List<Int> = ALLOWED_DIGITS,
    onSelectItem: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    EnumDropdownField(
        selectedItem = selectedItem,
        allItems = allItems,
        fieldTag = Tags.DIGITS_FIELD,
        menuTag = Tags.DIGITS_MENU,
        itemTag = Tags::digitsMenuItem,
        onSelectItem = onSelectItem,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun PeriodField(
    selectedItem: Duration = 30.seconds,
    allItems: List<Duration> = ALLOWED_PERIODS,
    onSelectItem: (Duration) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    EnumDropdownField(
        selectedItem = selectedItem,
        allItems = allItems,
        fieldTag = Tags.PERIOD_FIELD,
        menuTag = Tags.PERIOD_MENU,
        itemTag = Tags::periodMenuItem,
        toText = { it.inWholeSeconds.toString() },
        onSelectItem = onSelectItem,
        modifier = modifier,
    )
}

@Preview
@Composable
internal fun NameField(
    value: String = "name",
    error: NameError? = null,
    onValueChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ValidatedTextField(
        value = value,
        errorText = error?.text,
        onValueChange = onValueChange,
        fieldTag = Tags.NAME_FIELD,
        errorTag = Tags.NAME_FIELD_ERROR,
        modifier = modifier,
    )
}

@Preview
@Composable
internal fun SecretField(
    value: String = "secret",
    error: SecretError? = null,
    onValueChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ValidatedTextField(
        value = value,
        errorText = error?.text,
        onValueChange = onValueChange,
        fieldTag = Tags.SECRET_FIELD,
        errorTag = Tags.SECRET_FIELD_ERROR,
        visualTransformation = PasswordVisualTransformation('*'),
        modifier = modifier,
    )
}

/**
 * Every edit — a keystroke or a paste, which both arrive here as the field's whole new text — goes
 * through [CounterInputSanitizer], and an input it discards never reaches the caller. What does
 * reach the caller is either a number or `null` for an emptied field, so the only ways the counter
 * can be wrong are the two [CounterValidator] reports.
 */
@Preview
@Composable
internal fun CounterField(
    value: Long? = 0L,
    error: CounterError? = null,
    onValueChange: (Long?) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ValidatedTextField(
        value = value?.toString().orEmpty(),
        errorText = error?.text,
        onValueChange = { input ->
            when (val sanitized = CounterInputSanitizer.sanitize(input)) {
                is CounterInput.Accepted -> onValueChange(sanitized.counter)
                CounterInput.Discarded -> Unit
            }
        },
        fieldTag = Tags.COUNTER_FIELD,
        errorTag = Tags.COUNTER_FIELD_ERROR,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}
