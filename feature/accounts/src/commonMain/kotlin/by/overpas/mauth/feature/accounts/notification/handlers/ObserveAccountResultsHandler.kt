package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class ObserveAccountResultsHandler(private val accountResults: AccountResults) :
    ActionHandler<State, Message, Action, Nothing, Action.ObserveResults> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Action.ObserveResults,
    ) {
        launch {
            accountResults.results.collect { result ->
                safeForward(Action.Show(result.toNotification()))
            }
        }
    }

    private fun AccountResult.toNotification(): AccountsNotification =
        when (this) {
            is AccountResult.Added -> AccountsNotification.AccountAdded(accountId)
            is AccountResult.Edited -> AccountsNotification.ChangesSaved(accountId)
            is AccountResult.Imported -> AccountsNotification.AccountsImported(count)
        }
}
