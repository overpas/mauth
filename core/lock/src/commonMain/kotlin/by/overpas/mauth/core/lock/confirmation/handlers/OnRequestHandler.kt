package by.overpas.mauth.core.lock.confirmation.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Intent
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Label
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnRequestHandler(
    private val lockSettings: LockSettings,
    private val screenLock: ScreenLock,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnRequest> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnRequest,
    ) {
        launch {
            val isLockOn = screenLock.isSupported && lockSettings.isEnabled().getOrDefault(true)
            if (isLockOn) {
                safeDispatch(Message.PromptRequested(event.requestKey))
            } else {
                safePublish(Label.Confirmed(event.requestKey))
            }
        }
    }
}
