package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.SecretValidator
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnSecretChangeIntentHandler(
    private val secretValidator: SecretValidator,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnSecretChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnSecretChange) {
        launch {
            val newSecret = event.secret
            safeDispatch(Message.SecretChanged(newSecret))
            val error = secretValidator.validate(newSecret)
            safeDispatch(Message.SecretErrorChanged(error))
        }
    }
}
