package by.overpas.mauth.feature.otp.ui

object OtpTags {

    private const val TAG_PREFIX = "otp"

    const val LIST = "$TAG_PREFIX-list"

    fun code(index: Int): String =
        "$TAG_PREFIX-code-$index"
}
