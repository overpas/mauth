package by.overpas.mauth.core.google.oauth.response

import kotlinx.serialization.Serializable

@Serializable
internal data class EmailClaim(val email: String? = null)
