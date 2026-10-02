package by.overpas.mauth.feature.otp.ui

object OtpTags {

    private const val TAG_PREFIX = "otp"

    const val LIST = "$TAG_PREFIX-list"
    const val DELETE_MENU_ITEM = "$TAG_PREFIX-delete-menu-item"
    const val DELETE_CONFIRM_BUTTON = "$TAG_PREFIX-delete-confirm-button"

    fun code(index: Int): String =
        "$TAG_PREFIX-code-$index"
}
