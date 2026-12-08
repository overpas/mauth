package by.overpas.mauth.feature.accounts.notification

sealed interface AccountsNotification {

    data class CodeCopied(val title: String) : AccountsNotification

    data class AccountAdded(val accountId: String) : AccountsNotification

    data class AccountsImported(val count: Int) : AccountsNotification

    data class ChangesSaved(val accountId: String) : AccountsNotification
}
