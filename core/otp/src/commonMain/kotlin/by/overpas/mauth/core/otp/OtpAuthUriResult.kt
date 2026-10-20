package by.overpas.mauth.core.otp

sealed interface OtpAuthUriResult {

    data class Account(
        val name: String?,
        val issuer: String?,
        val config: OtpConfig,
    ) : OtpAuthUriResult

    data object NotAnAccount : OtpAuthUriResult
}
