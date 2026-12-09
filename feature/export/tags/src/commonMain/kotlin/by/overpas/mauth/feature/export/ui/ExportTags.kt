package by.overpas.mauth.feature.export.ui

object ExportTags {

    private const val TAG_PREFIX = "export"

    const val PICK_ROOT_CONTAINER = "$TAG_PREFIX-pick-root-container"
    const val PICK_CLOSE_BUTTON = "$TAG_PREFIX-pick-close-button"
    const val PICK_TITLE = "$TAG_PREFIX-pick-title"
    const val PICK_INTRO = "$TAG_PREFIX-pick-intro"
    const val PICK_HEADING = "$TAG_PREFIX-pick-heading"
    const val PICK_CODES_ITEM = "$TAG_PREFIX-pick-codes-item"
    const val PICK_SINGLE_ITEM = "$TAG_PREFIX-pick-single-item"
    const val PICK_FILE_ITEM = "$TAG_PREFIX-pick-file-item"

    const val CHOOSE_ROOT_CONTAINER = "$TAG_PREFIX-choose-root-container"
    const val CHOOSE_BACK_BUTTON = "$TAG_PREFIX-choose-back-button"
    const val CHOOSE_TITLE = "$TAG_PREFIX-choose-title"
    const val CHOOSE_TICKED_LINE = "$TAG_PREFIX-choose-ticked-line"
    const val CHOOSE_TICK_ALL_BUTTON = "$TAG_PREFIX-choose-tick-all-button"
    const val CHOOSE_ITEM_PREFIX = "$TAG_PREFIX-choose-item"
    const val CHOOSE_UNAVAILABLE_PREFIX = "$TAG_PREFIX-choose-unavailable"
    const val CHOOSE_UNAVAILABLE_HEADING = "$TAG_PREFIX-choose-unavailable-heading"
    const val CHOOSE_UNAVAILABLE_MESSAGE = "$TAG_PREFIX-choose-unavailable-message"
    const val CHOOSE_SHOW_BUTTON = "$TAG_PREFIX-choose-show-button"
    const val CHOOSE_HINT = "$TAG_PREFIX-choose-hint"

    const val WARNING_TITLE = "$TAG_PREFIX-warning-title"
    const val WARNING_MESSAGE = "$TAG_PREFIX-warning-message"
    const val WARNING_CONFIRM_BUTTON = "$TAG_PREFIX-warning-confirm-button"
    const val WARNING_CANCEL_BUTTON = "$TAG_PREFIX-warning-cancel-button"

    const val CODES_ROOT_CONTAINER = "$TAG_PREFIX-codes-root-container"
    const val CODES_CLOSE_BUTTON = "$TAG_PREFIX-codes-close-button"
    const val CODES_TITLE = "$TAG_PREFIX-codes-title"
    const val CODES_POSITION = "$TAG_PREFIX-codes-position"
    const val CODES_PROGRESS_MARK = "$TAG_PREFIX-codes-progress-mark"
    const val CODES_PROGRESS_LINE = "$TAG_PREFIX-codes-progress-line"
    const val CODES_ACCOUNT_TITLE = "$TAG_PREFIX-codes-account-title"
    const val CODES_ACCOUNT_SUBTITLE = "$TAG_PREFIX-codes-account-subtitle"
    const val CODES_QR = "$TAG_PREFIX-codes-qr"
    const val CODES_ACCOUNTS = "$TAG_PREFIX-codes-accounts"
    const val CODES_HELP = "$TAG_PREFIX-codes-help"
    const val CODES_PREVIOUS_BUTTON = "$TAG_PREFIX-codes-previous-button"
    const val CODES_NEXT_BUTTON = "$TAG_PREFIX-codes-next-button"
    const val CODES_DONE_BUTTON = "$TAG_PREFIX-codes-done-button"

    fun indexed(
        prefix: String,
        index: Int,
    ): String =
        "$prefix-$index"
}
