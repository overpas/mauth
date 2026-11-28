package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.SecretError
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private val INCOMPLETE_SECRET_PAUSE = 1.seconds

@Inject
internal class CheckSecretLengthHandler :
    ActionHandler<State, Message, Action, Label, Action.CheckSecretLength> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.CheckSecretLength,
    ) {
        launch {
            delay(INCOMPLETE_SECRET_PAUSE)
            if (state.secret == event.secret) {
                safeDispatch(Message.SecretErrorChanged(SecretError.Incomplete))
            }
        }
    }
}
