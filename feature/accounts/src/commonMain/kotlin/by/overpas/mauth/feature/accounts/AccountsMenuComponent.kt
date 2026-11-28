package by.overpas.mauth.feature.accounts

interface AccountsMenuComponent {

    fun onAccountLongClick(accountId: String)

    fun onDismiss()

    fun onNextCodeClick()

    fun onEditClick()

    fun onRemoveClick()

    fun onRemoveConfirm()

    fun onRemoveCancel()
}
