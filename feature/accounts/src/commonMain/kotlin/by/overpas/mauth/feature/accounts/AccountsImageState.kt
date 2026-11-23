package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.image.ImageProblem

data class AccountsImageState(
    val isPickerRequested: Boolean = false,
    val isReading: Boolean = false,
    val isReadingShown: Boolean = false,
    val problem: ImageProblem? = null,
)
