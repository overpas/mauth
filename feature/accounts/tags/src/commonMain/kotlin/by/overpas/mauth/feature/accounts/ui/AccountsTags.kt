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

    fun account(index: Int): String =
        "$ACCOUNT_PREFIX$index"
}
