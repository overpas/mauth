package by.overpas.mauth.core.otp

data class GeneratedOtp(
    val code: String,
    val secondsLeft: Int?,
)
