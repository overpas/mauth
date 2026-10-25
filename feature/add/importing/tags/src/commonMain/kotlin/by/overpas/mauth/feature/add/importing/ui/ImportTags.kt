package by.overpas.mauth.feature.add.importing.ui

object ImportTags {

    private const val TAG_PREFIX = "import"

    const val PICK_ROOT_CONTAINER = "$TAG_PREFIX-pick-root-container"
    const val PICK_CLOSE_BUTTON = "$TAG_PREFIX-pick-close-button"
    const val PICK_TITLE = "$TAG_PREFIX-pick-title"
    const val PICK_GOOGLE_ITEM = "$TAG_PREFIX-pick-google-item"
    const val PICK_SCAN_QR_BUTTON = "$TAG_PREFIX-pick-scan-qr-button"
    const val PICK_ENTER_MANUALLY_BUTTON = "$TAG_PREFIX-pick-enter-manually-button"
    const val PICK_NOTE = "$TAG_PREFIX-pick-note"

    const val STEPS_ROOT_CONTAINER = "$TAG_PREFIX-steps-root-container"
    const val STEPS_BACK_BUTTON = "$TAG_PREFIX-steps-back-button"
    const val STEPS_NOTE = "$TAG_PREFIX-steps-note"
    const val STEPS_SCAN_BUTTON = "$TAG_PREFIX-steps-scan-button"

    const val SCANNER_ROOT_CONTAINER = "$TAG_PREFIX-scanner-root-container"
    const val SCANNER_CLOSE_BUTTON = "$TAG_PREFIX-scanner-close-button"
    const val SCANNER_TITLE = "$TAG_PREFIX-scanner-title"
    const val SCANNER_TORCH_BUTTON = "$TAG_PREFIX-scanner-torch-button"
    const val SCANNER_HINT = "$TAG_PREFIX-scanner-hint"
    const val SCANNER_NOTICE = "$TAG_PREFIX-scanner-notice"
    const val SCANNER_PROGRESS_TITLE = "$TAG_PREFIX-scanner-progress-title"
    const val SCANNER_PROGRESS_ACCOUNTS = "$TAG_PREFIX-scanner-progress-accounts"
    const val SCANNER_PROGRESS_MARK = "$TAG_PREFIX-scanner-progress-mark"
    const val SCANNER_STOP_BUTTON = "$TAG_PREFIX-scanner-stop-button"

    const val MISSING_TITLE = "$TAG_PREFIX-missing-title"
    const val MISSING_MESSAGE = "$TAG_PREFIX-missing-message"
    const val MISSING_SCAN_BUTTON = "$TAG_PREFIX-missing-scan-button"
    const val MISSING_REVIEW_BUTTON = "$TAG_PREFIX-missing-review-button"
    const val MISSING_CANCEL_BUTTON = "$TAG_PREFIX-missing-cancel-button"

    const val REVIEW_ROOT_CONTAINER = "$TAG_PREFIX-review-root-container"
    const val REVIEW_BACK_BUTTON = "$TAG_PREFIX-review-back-button"
    const val REVIEW_HEADING = "$TAG_PREFIX-review-heading"
    const val REVIEW_TICKED_LINE = "$TAG_PREFIX-review-ticked-line"
    const val REVIEW_TICK_ALL_BUTTON = "$TAG_PREFIX-review-tick-all-button"
    const val REVIEW_ITEM_PREFIX = "$TAG_PREFIX-review-item"
    const val REVIEW_NEW_SECTION = "new"
    const val REVIEW_SKIPPED_SECTION = "skipped"
    const val REVIEW_UNSUPPORTED_SECTION = "unsupported"
    const val REVIEW_IMPORT_BUTTON = "$TAG_PREFIX-review-import-button"
    const val REVIEW_HINT = "$TAG_PREFIX-review-hint"
    const val REVIEW_ERROR = "$TAG_PREFIX-review-error"

    const val CAMERA_RATIONALE_TITLE = "$TAG_PREFIX-camera-rationale-title"
    const val CAMERA_RATIONALE_MESSAGE = "$TAG_PREFIX-camera-rationale-message"
    const val CAMERA_RATIONALE_NOTE = "$TAG_PREFIX-camera-rationale-note"
    const val CAMERA_RATIONALE_DISMISS_BUTTON = "$TAG_PREFIX-camera-rationale-dismiss-button"
    const val CAMERA_RATIONALE_CONFIRM_BUTTON = "$TAG_PREFIX-camera-rationale-confirm-button"
    const val CAMERA_OFF_TITLE = "$TAG_PREFIX-camera-off-title"
    const val CAMERA_OFF_MESSAGE = "$TAG_PREFIX-camera-off-message"
    const val CAMERA_OFF_MANUAL_BUTTON = "$TAG_PREFIX-camera-off-manual-button"
    const val CAMERA_OFF_SETTINGS_BUTTON = "$TAG_PREFIX-camera-off-settings-button"

    fun reviewItem(
        section: String,
        index: Int,
    ): String =
        "$REVIEW_ITEM_PREFIX-$section-$index"

    fun progressMark(index: Int): String =
        "$SCANNER_PROGRESS_MARK-$index"
}
