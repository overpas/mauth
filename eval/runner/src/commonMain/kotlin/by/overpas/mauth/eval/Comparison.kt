package by.overpas.mauth.eval

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class Comparison(
    @SerialName("expected")
    val expected: List<String>,
    @SerialName("actual")
    val actual: List<String>,
) {

    val missing: List<String>
        get() = expected - actual.toSet()
}
