package by.overpas.mauth.eval

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ExpectationResult(
    @SerialName("rep")
    val rep: Int,
    @SerialName("passed")
    val isPassed: Boolean,
    @SerialName("skillsUsed")
    val skillsUsed: Comparison,
    @SerialName("filesRead")
    val filesRead: Comparison,
)
