package by.overpass.mauth.core.otp

data class OtpInfo(
    val id: String,
    val name: String?,
    val issuer: String?,
    val note: String? = null,
    val usageCount: Long = 0L,
    val config: OtpConfig,
)
