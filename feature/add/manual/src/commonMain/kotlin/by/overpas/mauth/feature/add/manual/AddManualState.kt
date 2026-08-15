package by.overpas.mauth.feature.add.manual

import androidx.compose.runtime.Stable
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType

@Stable
data class AddManualState(
    val name: String = "",
    val issuer: String = "",
    val secret: String = "",
    val secretError: SecretError? = null,
    val showAdditionalProperties: Boolean = false,
    val type: OtpType = OtpType.TOTP,
    val hashingAlgorithm: HashingAlgorithm = HashingAlgorithm.SHA1,
    val period: Long = 30L,
    val counter: Int = 0,
    val digits: Int = 6,
) {

    constructor(state: AddManualStore.State) : this(
        name = state.name,
        issuer = state.issuer,
        secret = state.secret,
        secretError = state.secretError,
        showAdditionalProperties = state.showAdditionalProperties,
        type = state.type,
        hashingAlgorithm = state.hashingAlgorithm,
        period = state.period,
        counter = state.counter,
        digits = state.digits
    )
}
