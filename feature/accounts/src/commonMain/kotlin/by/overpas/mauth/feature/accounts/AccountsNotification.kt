package by.overpas.mauth.feature.accounts

sealed interface AccountsNotification {

    data class CodeCopied(val title: String) : AccountsNotification

    data object EditComingSoon : AccountsNotification
}
