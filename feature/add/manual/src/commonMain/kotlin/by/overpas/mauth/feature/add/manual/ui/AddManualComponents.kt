package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import by.overpas.mauth.core.design.ic_eye
import by.overpas.mauth.core.design.ic_eye_off
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.Callout
import by.overpas.mauth.core.design.ui.Disclosure
import by.overpas.mauth.core.design.ui.FlatbirdIconButton
import by.overpas.mauth.core.design.ui.FlatbirdSelect
import by.overpas.mauth.core.design.ui.FlatbirdTextField
import by.overpas.mauth.core.design.ui.FlatbirdTextFieldKind
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.SegmentedControl
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.add_manual_additional_properties_summary_hotp
import by.overpas.mauth.core.strings.add_manual_additional_properties_summary_totp
import by.overpas.mauth.core.strings.add_manual_additional_properties_title
import by.overpas.mauth.core.strings.add_manual_counter_error_empty_message
import by.overpas.mauth.core.strings.add_manual_counter_error_out_of_range_message
import by.overpas.mauth.core.strings.add_manual_counter_label
import by.overpas.mauth.core.strings.add_manual_counter_placeholder
import by.overpas.mauth.core.strings.add_manual_digits_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha1_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha256_label
import by.overpas.mauth.core.strings.add_manual_hashing_algorithm_sha512_label
import by.overpas.mauth.core.strings.add_manual_issuer_hint
import by.overpas.mauth.core.strings.add_manual_issuer_label
import by.overpas.mauth.core.strings.add_manual_issuer_placeholder
import by.overpas.mauth.core.strings.add_manual_name_error_empty_message
import by.overpas.mauth.core.strings.add_manual_name_hint
import by.overpas.mauth.core.strings.add_manual_name_label
import by.overpas.mauth.core.strings.add_manual_name_placeholder
import by.overpas.mauth.core.strings.add_manual_note_label
import by.overpas.mauth.core.strings.add_manual_note_placeholder
import by.overpas.mauth.core.strings.add_manual_notice_invalid_fields_one
import by.overpas.mauth.core.strings.add_manual_notice_invalid_fields_three
import by.overpas.mauth.core.strings.add_manual_notice_invalid_fields_two
import by.overpas.mauth.core.strings.add_manual_notice_store_error
import by.overpas.mauth.core.strings.add_manual_notice_title
import by.overpas.mauth.core.strings.add_manual_period_label
import by.overpas.mauth.core.strings.add_manual_period_option_label
import by.overpas.mauth.core.strings.add_manual_secret_error_empty_message
import by.overpas.mauth.core.strings.add_manual_secret_error_incomplete_message
import by.overpas.mauth.core.strings.add_manual_secret_error_invalid_message
import by.overpas.mauth.core.strings.add_manual_secret_hide_description
import by.overpas.mauth.core.strings.add_manual_secret_hint
import by.overpas.mauth.core.strings.add_manual_secret_label
import by.overpas.mauth.core.strings.add_manual_secret_placeholder
import by.overpas.mauth.core.strings.add_manual_secret_show_description
import by.overpas.mauth.core.strings.add_manual_type_hotp_hint
import by.overpas.mauth.core.strings.add_manual_type_hotp_label
import by.overpas.mauth.core.strings.add_manual_type_label
import by.overpas.mauth.core.strings.add_manual_type_totp_hint
import by.overpas.mauth.core.strings.add_manual_type_totp_label
import by.overpas.mauth.feature.add.manual.AddManualNotice
import by.overpas.mauth.feature.add.manual.AddManualState
import by.overpas.mauth.feature.add.manual.CounterError
import by.overpas.mauth.feature.add.manual.CounterInput
import by.overpas.mauth.feature.add.manual.CounterInputSanitizer
import by.overpas.mauth.feature.add.manual.NameError
import by.overpas.mauth.feature.add.manual.SecretError
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import by.overpas.mauth.core.design.Res as DesignRes

private val ALLOWED_DIGITS = (5..9).toList()

private val ALLOWED_PERIODS = listOf(10.seconds, 30.seconds, 60.seconds, 90.seconds)

val OtpType.text: String
    @Composable
    get() =
        when (this) {
            OtpType.HOTP -> stringResource(Res.string.add_manual_type_hotp_label)
            OtpType.TOTP -> stringResource(Res.string.add_manual_type_totp_label)
        }

val OtpType.hint: String
    @Composable
    get() =
        when (this) {
            OtpType.HOTP -> stringResource(Res.string.add_manual_type_hotp_hint)
            OtpType.TOTP -> stringResource(Res.string.add_manual_type_totp_hint)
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
            SecretError.Incomplete -> stringResource(Res.string.add_manual_secret_error_incomplete_message)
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

            is CounterError.OutOfRange -> stringResource(
                Res.string.add_manual_counter_error_out_of_range_message,
                min,
                max,
            )
        }

val AddManualNotice.body: String
    @Composable
    get() =
        when (this) {
            is AddManualNotice.InvalidFields -> when (count) {
                1 -> stringResource(Res.string.add_manual_notice_invalid_fields_one)
                2 -> stringResource(Res.string.add_manual_notice_invalid_fields_two)
                else -> stringResource(Res.string.add_manual_notice_invalid_fields_three)
            }

            is AddManualNotice.StoreError -> stringResource(Res.string.add_manual_notice_store_error)
        }

val AddManualState.summary: String
    @Composable
    get() =
        when (type) {
            OtpType.TOTP -> stringResource(
                Res.string.add_manual_additional_properties_summary_totp,
                type.text,
                hashingAlgorithm.text,
                digits,
                period.inWholeSeconds,
            )

            OtpType.HOTP -> stringResource(
                Res.string.add_manual_additional_properties_summary_hotp,
                type.text,
                hashingAlgorithm.text,
                digits,
            )
        }

@Composable
internal fun AdditionalPropertiesSection(
    state: AddManualState,
    onToggle: () -> Unit,
    onSelectType: (OtpType) -> Unit,
    onSelectHashingAlgorithm: (HashingAlgorithm) -> Unit,
    onPeriodChange: (Duration) -> Unit,
    onCounterChange: (Long?) -> Unit,
    onDigitsChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Disclosure(
        title = stringResource(Res.string.add_manual_additional_properties_title),
        summary = state.summary,
        isOpen = state.areAdditionalPropertiesShown,
        onToggle = onToggle,
        headerTag = AddManualTags.ADDITIONAL_PROPERTIES_LABEL,
        modifier = modifier,
    ) {
        TypeControl(selected = state.type, onSelect = onSelectType)
        HashingAlgorithmControl(selected = state.hashingAlgorithm, onSelect = onSelectHashingAlgorithm)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        ) {
            DigitsField(
                selected = state.digits,
                onSelect = onDigitsChange,
                modifier = Modifier.weight(1f),
            )
            when (state.type) {
                OtpType.HOTP -> {
                    CounterField(
                        value = state.counter,
                        error = state.counterError,
                        onValueChange = onCounterChange,
                        modifier = Modifier.weight(1f),
                    )
                }

                OtpType.TOTP -> {
                    PeriodField(
                        selected = state.period,
                        onSelect = onPeriodChange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
internal fun NoticeCallout(
    notice: AddManualNotice,
    modifier: Modifier = Modifier,
) {
    Callout(
        title = stringResource(Res.string.add_manual_notice_title),
        body = notice.body,
        titleTag = AddManualTags.BANNER_TITLE,
        bodyTag = AddManualTags.BANNER_BODY,
        modifier = modifier.testTag(AddManualTags.BANNER),
    )
}

@Preview
@Composable
internal fun TypeControl(
    selected: OtpType = OtpType.TOTP,
    onSelect: (OtpType) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SegmentedControl(
        options = OtpType.entries,
        selected = selected,
        onSelect = onSelect,
        label = stringResource(Res.string.add_manual_type_label),
        optionText = { type -> type.text },
        optionTag = AddManualTags::typeOption,
        modifier = modifier,
        hint = selected.hint,
    )
}

@Preview
@Composable
internal fun HashingAlgorithmControl(
    selected: HashingAlgorithm = HashingAlgorithm.SHA1,
    onSelect: (HashingAlgorithm) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SegmentedControl(
        options = HashingAlgorithm.entries,
        selected = selected,
        onSelect = onSelect,
        label = stringResource(Res.string.add_manual_hashing_algorithm_label),
        optionText = { algorithm -> algorithm.text },
        optionTag = AddManualTags::hashingAlgorithmOption,
        modifier = modifier,
    )
}

@Preview
@Composable
internal fun DigitsField(
    selected: Int = 6,
    onSelect: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    FlatbirdSelect(
        options = ALLOWED_DIGITS,
        selected = selected,
        onSelect = onSelect,
        label = stringResource(Res.string.add_manual_digits_label),
        optionText = { digits -> digits.toString() },
        fieldTag = AddManualTags.DIGITS_FIELD,
        optionTag = AddManualTags::digitsMenuItem,
        modifier = modifier,
    )
}

@Preview
@Composable
internal fun PeriodField(
    selected: Duration = 30.seconds,
    onSelect: (Duration) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    FlatbirdSelect(
        options = ALLOWED_PERIODS,
        selected = selected,
        onSelect = onSelect,
        label = stringResource(Res.string.add_manual_period_label),
        optionText = { period -> stringResource(Res.string.add_manual_period_option_label, period.inWholeSeconds) },
        fieldTag = AddManualTags.PERIOD_FIELD,
        optionTag = AddManualTags::periodMenuItem,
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
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_name_label),
        fieldTag = AddManualTags.NAME_FIELD,
        errorTag = AddManualTags.NAME_FIELD_ERROR,
        modifier = modifier,
        placeholder = stringResource(Res.string.add_manual_name_placeholder),
        hint = stringResource(Res.string.add_manual_name_hint),
        error = error?.text,
    )
}

@Preview
@Composable
internal fun IssuerField(
    value: String = "issuer",
    onValueChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_issuer_label),
        fieldTag = AddManualTags.ISSUER_FIELD,
        modifier = modifier,
        placeholder = stringResource(Res.string.add_manual_issuer_placeholder),
        hint = stringResource(Res.string.add_manual_issuer_hint),
    )
}

@Preview
@Composable
internal fun SecretField(
    value: String = "secret",
    error: SecretError? = null,
    isRevealed: Boolean = false,
    onValueChange: (String) -> Unit = {},
    onRevealClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_secret_label),
        fieldTag = AddManualTags.SECRET_FIELD,
        errorTag = AddManualTags.SECRET_FIELD_ERROR,
        modifier = modifier,
        kind = FlatbirdTextFieldKind.Secret(isRevealed = isRevealed),
        placeholder = stringResource(Res.string.add_manual_secret_placeholder),
        hint = stringResource(Res.string.add_manual_secret_hint),
        error = error?.text,
        trailing = {
            FlatbirdIconButton(
                icon = if (isRevealed) DesignRes.drawable.ic_eye_off else DesignRes.drawable.ic_eye,
                contentDescription = stringResource(
                    if (isRevealed) {
                        Res.string.add_manual_secret_hide_description
                    } else {
                        Res.string.add_manual_secret_show_description
                    },
                ),
                onClick = onRevealClick,
                modifier = Modifier.testTag(AddManualTags.SECRET_REVEAL_BUTTON),
                tone = FlatbirdTone.Secondary,
            )
        },
    )
}

@Preview
@Composable
internal fun NoteField(
    value: String = "note",
    onValueChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    FlatbirdTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.add_manual_note_label),
        fieldTag = AddManualTags.NOTE_FIELD,
        modifier = modifier,
        kind = FlatbirdTextFieldKind.Multiline(),
        placeholder = stringResource(Res.string.add_manual_note_placeholder),
    )
}

@Preview
@Composable
internal fun CounterField(
    value: Long? = 0L,
    error: CounterError? = null,
    onValueChange: (Long?) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    FlatbirdTextField(
        value = value?.toString().orEmpty(),
        onValueChange = { input ->
            when (val sanitized = CounterInputSanitizer.sanitize(input)) {
                is CounterInput.Accepted -> onValueChange(sanitized.counter)
                CounterInput.Discarded -> Unit
            }
        },
        label = stringResource(Res.string.add_manual_counter_label),
        fieldTag = AddManualTags.COUNTER_FIELD,
        errorTag = AddManualTags.COUNTER_FIELD_ERROR,
        modifier = modifier,
        kind = FlatbirdTextFieldKind.Number,
        placeholder = stringResource(Res.string.add_manual_counter_placeholder),
        error = error?.text,
        imeAction = ImeAction.Done,
    )
}
