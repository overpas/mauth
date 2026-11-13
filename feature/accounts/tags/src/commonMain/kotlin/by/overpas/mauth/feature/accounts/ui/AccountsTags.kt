package by.overpas.mauth.feature.accounts.ui

object AccountsTags {

    private const val TAG_PREFIX = "accounts"

    const val ACCOUNT_PREFIX = "$TAG_PREFIX-account-"
    const val ROOT_CONTAINER = "$TAG_PREFIX-root-container"
    const val ADD_BUTTON = "$TAG_PREFIX-add-button"
    const val EMPTY_STATE = "$TAG_PREFIX-empty-state"
    const val SEARCH_FIELD = "$TAG_PREFIX-search-field"
    const val SEARCH_CLEAR_BUTTON = "$TAG_PREFIX-search-clear-button"
    const val HINT = "$TAG_PREFIX-hint"
    const val SEARCH_COUNT = "$TAG_PREFIX-search-count"
    const val NO_MATCH_STATE = "$TAG_PREFIX-no-match-state"
    const val NO_MATCH_CLEAR_BUTTON = "$TAG_PREFIX-no-match-clear-button"
    const val BAR = "$TAG_PREFIX-bar"
    const val BAR_SEARCH_BUTTON = "$TAG_PREFIX-bar-search-button"
    const val TOAST = "$TAG_PREFIX-toast"
    const val MENU_NEXT_CODE_ITEM = "$TAG_PREFIX-menu-next-code-item"
    const val MENU_EDIT_ITEM = "$TAG_PREFIX-menu-edit-item"
    const val MENU_REMOVE_ITEM = "$TAG_PREFIX-menu-remove-item"
    const val REMOVE_CONFIRM_BUTTON = "$TAG_PREFIX-remove-confirm-button"
    const val REMOVE_CANCEL_BUTTON = "$TAG_PREFIX-remove-cancel-button"
    const val ADD_MENU_SCRIM = "$TAG_PREFIX-add-menu-scrim"
    const val ADD_MENU_SCAN_ITEM = "$TAG_PREFIX-add-menu-scan-item"
    const val ADD_MENU_MANUAL_ITEM = "$TAG_PREFIX-add-menu-manual-item"
    const val ADD_MENU_IMPORT_ITEM = "$TAG_PREFIX-add-menu-import-item"
    const val ADD_MENU_IMAGE_ITEM = "$TAG_PREFIX-add-menu-image-item"
    const val EMPTY_IMPORT_BUTTON = "$TAG_PREFIX-empty-import-button"
    const val IMAGE_READING = "$TAG_PREFIX-image-reading"
    const val IMAGE_PROBLEM_TITLE = "$TAG_PREFIX-image-problem-title"
    const val IMAGE_PROBLEM_MESSAGE = "$TAG_PREFIX-image-problem-message"
    const val IMAGE_PROBLEM_CLOSE_BUTTON = "$TAG_PREFIX-image-problem-close-button"
    const val IMAGE_PROBLEM_CHOOSE_ANOTHER_BUTTON =
        "$TAG_PREFIX-image-problem-choose-another-button"
    const val CAMERA_RATIONALE_TITLE = "$TAG_PREFIX-camera-rationale-title"
    const val CAMERA_RATIONALE_MESSAGE = "$TAG_PREFIX-camera-rationale-message"
    const val CAMERA_RATIONALE_NOTE = "$TAG_PREFIX-camera-rationale-note"
    const val CAMERA_RATIONALE_DISMISS_BUTTON = "$TAG_PREFIX-camera-rationale-dismiss-button"
    const val CAMERA_RATIONALE_CONFIRM_BUTTON = "$TAG_PREFIX-camera-rationale-confirm-button"
    const val CAMERA_OFF_TITLE = "$TAG_PREFIX-camera-off-title"
    const val CAMERA_OFF_MESSAGE = "$TAG_PREFIX-camera-off-message"
    const val CAMERA_OFF_MANUAL_BUTTON = "$TAG_PREFIX-camera-off-manual-button"
    const val CAMERA_OFF_SETTINGS_BUTTON = "$TAG_PREFIX-camera-off-settings-button"

    fun account(index: Int): String =
        "$ACCOUNT_PREFIX$index"
}
