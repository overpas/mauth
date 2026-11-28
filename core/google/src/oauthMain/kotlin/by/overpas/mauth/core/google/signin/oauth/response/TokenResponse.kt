package by.overpas.mauth.core.google.signin.oauth.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("id_token") val idToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long = 0L,
    val scope: String? = null,
) {

    override fun toString(): String =
        "TokenResponse(redacted)"
}
