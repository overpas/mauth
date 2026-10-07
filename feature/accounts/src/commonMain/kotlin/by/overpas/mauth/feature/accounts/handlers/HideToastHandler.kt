package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private val TOAST_DURATION = 2.seconds

@Inject
internal class HideToastHandler : ActionHandler<State, Message, Action, Label, Action.HideToast> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Action.HideToast) {
        launch {
            delay(TOAST_DURATION)
            safeDispatch(Message.ToastHidden(event.toastId))
        }
    }
}
