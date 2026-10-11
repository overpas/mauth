package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.OtpType
import dev.zacsweers.metro.Inject

@Inject
internal class AddManualValidator(
    private val nameValidator: NameValidator,
    private val secretValidator: SecretValidator,
    private val counterValidator: CounterValidator,
) {

    fun validate(state: AddManualStore.State): AddManualErrors =
        AddManualErrors(
            nameError = nameValidator.validate(state.name),
            secretError = secretValidator.validate(state.secret),
            counterError = when (state.type) {
                OtpType.HOTP -> counterValidator.validate(state.counter)
                OtpType.TOTP -> null
            },
        )
}
