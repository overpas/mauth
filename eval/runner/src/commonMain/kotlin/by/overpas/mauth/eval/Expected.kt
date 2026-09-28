package by.overpas.mauth.eval

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Expected(
    @SerialName("skillsUsed")
    val skillsUsed: List<String> = emptyList(),
    @SerialName("filesRead")
    val filesRead: List<String> = emptyList(),
)
