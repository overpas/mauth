package by.overpas.mauth.core.otp

internal data class Tick(
    val window: Long,
    val code: String,
    val secondsLeft: Int,
)
