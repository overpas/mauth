package by.overpas.mauth.feature.otp

data class OtpState(
    val otps: List<OtpItem>,
    val menuOtpId: String? = null,
    val isDeleteConfirmationShown: Boolean = false,
)
