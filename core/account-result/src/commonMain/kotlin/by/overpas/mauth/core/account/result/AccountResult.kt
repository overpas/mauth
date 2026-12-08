package by.overpas.mauth.core.account.result

sealed interface AccountResult {

    data class Added(val accountId: String) : AccountResult

    data class Edited(val accountId: String) : AccountResult

    data class Imported(val count: Int) : AccountResult
}
