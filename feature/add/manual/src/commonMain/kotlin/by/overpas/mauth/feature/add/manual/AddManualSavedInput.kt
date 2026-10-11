package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlinx.serialization.Serializable
import kotlin.time.Duration

@Serializable
internal data class AddManualSavedInput(
    val name: String,
    val issuer: String,
    val note: String,
    val areAdditionalPropertiesShown: Boolean,
    val type: OtpType,
    val hashingAlgorithm: HashingAlgorithm,
    val period: Duration,
    val counter: Long?,
    val digits: Int,
) {

    constructor(state: AddManualStore.State) : this(
        name = state.name,
        issuer = state.issuer,
        note = state.note,
        areAdditionalPropertiesShown = state.areAdditionalPropertiesShown,
        type = state.type,
        hashingAlgorithm = state.hashingAlgorithm,
        period = state.period,
        counter = state.counter,
        digits = state.digits,
    )

    fun toState(): AddManualStore.State =
        AddManualStore.State(
            name = name,
            issuer = issuer,
            note = note,
            areAdditionalPropertiesShown = areAdditionalPropertiesShown,
            type = type,
            hashingAlgorithm = hashingAlgorithm,
            period = period,
            counter = counter,
            digits = digits,
        )
}
