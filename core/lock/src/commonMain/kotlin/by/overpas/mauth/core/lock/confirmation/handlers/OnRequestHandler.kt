package by.overpas.mauth.core.lock.confirmation.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLockStatus
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Intent
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Label
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnRequestHandler(private val appLockStatus: AppLockStatus) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnRequest> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnRequest,
    ) {
        launch {
            if (appLockStatus.isOn()) {
                safeDispatch(Message.PromptRequested(event.requestKey))
            } else {
                safePublish(Label.Confirmed(event.requestKey))
            }
        }
    }
}
