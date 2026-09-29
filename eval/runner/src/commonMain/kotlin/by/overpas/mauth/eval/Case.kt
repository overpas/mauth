package by.overpas.mauth.eval

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Case(
    @SerialName("id")
    val id: String,
    @SerialName("input")
    val input: String,
    @SerialName("expected")
    val expected: Expected? = null,
)
