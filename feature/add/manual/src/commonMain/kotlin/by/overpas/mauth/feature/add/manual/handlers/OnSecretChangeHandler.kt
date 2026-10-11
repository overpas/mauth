package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnSecretChangeHandler : IntentHandler<State, Message, Nothing, Label, Intent.OnSecretChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnSecretChange) {
        launch {
            safeDispatch(Message.SecretChanged(event.secret))
            safeDispatch(Message.SecretErrorChanged(null))
        }
    }
}
