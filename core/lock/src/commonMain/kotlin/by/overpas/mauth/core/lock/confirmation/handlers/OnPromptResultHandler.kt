package by.overpas.mauth.core.lock.confirmation.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Intent
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Label
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import dev.zacsweers.metro.Inject

@Inject
internal class OnPromptResultHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnPromptResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnPromptResult,
    ) {
        val requestKey = state.requestKey
        dispatch(Message.RequestCleared)
        if (event.result == DeviceAuthResult.Confirmed && requestKey != null) {
            publish(Label.Confirmed(requestKey))
        }
    }
}
