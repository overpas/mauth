package by.overpas.mauth.feature.accounts

sealed interface AccountsToast {

    data class CodeCopied(val title: String) : AccountsToast

    data object EditComingSoon : AccountsToast
}
