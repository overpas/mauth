package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.camera.access.CameraAccessStep
import by.overpas.mauth.feature.accounts.image.ImageProblem
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.notification.AccountsNotification

data class AccountsState(
    val items: List<AccountItem>,
    val isLoaded: Boolean = false,
    val hasAccounts: Boolean = false,
    val searchQuery: String = "",
    val trimmedSearchQuery: String = "",
    val isSearching: Boolean = false,
    val menuAccount: AccountItem? = null,
    val confirmationAccount: AccountItem? = null,
    val notification: AccountsNotification? = null,
    val markedAccountId: String? = null,
    val isAddMenuOpen: Boolean = false,
    val isCameraAvailable: Boolean = false,
    val cameraAccessStep: CameraAccessStep? = null,
    val isCameraAccessRequested: Boolean = false,
    val isImagePickerRequested: Boolean = false,
    val isImageReadingShown: Boolean = false,
    val imageProblem: ImageProblem? = null,
)
