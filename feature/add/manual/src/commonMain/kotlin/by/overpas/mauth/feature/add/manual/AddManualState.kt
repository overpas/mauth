package by.overpas.mauth.feature.add.manual

import androidx.compose.runtime.Stable
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Stable
data class AddManualState(
    val name: String = "",
    val nameError: NameError? = null,
    val issuer: String = "",
    val secret: String = "",
    val secretError: SecretError? = null,
    val note: String = "",
    val areAdditionalPropertiesShown: Boolean = false,
    val type: OtpType = OtpType.TOTP,
    val hashingAlgorithm: HashingAlgorithm = HashingAlgorithm.SHA1,
    val period: Duration = 30.seconds,
    val counter: Long = 0L,
    val digits: Int = 6,
    val notice: AddManualNotice? = null,
    val isSecretRevealed: Boolean = false,
    val isSaveEnabled: Boolean = false,
    val isSaveHintShown: Boolean = true,
) {

    internal constructor(state: AddManualStore.State) : this(
        name = state.name,
        nameError = state.nameError,
        issuer = state.issuer,
        secret = state.secret,
        secretError = state.secretError,
        note = state.note,
        areAdditionalPropertiesShown = state.areAdditionalPropertiesShown,
        type = state.type,
        hashingAlgorithm = state.hashingAlgorithm,
        period = state.period,
        counter = state.counter,
        digits = state.digits,
        notice = state.toNotice(),
        isSaveEnabled = state.isSaveEnabled,
        isSaveHintShown = state.name.isBlank() || state.secret.normalizeSecret().isEmpty(),
    )
}
