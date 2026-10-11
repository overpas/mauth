package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.SecretError
import by.overpas.mauth.feature.add.manual.SecretValidator
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnSecretChangeHandler(
    private val secretValidator: SecretValidator,
    private val validator: AddManualValidator,
) : IntentHandler<State, Message, Action, Label, Intent.OnSecretChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnSecretChange) {
        launch {
            safeDispatch(Message.SecretChanged(event.secret))
            val error = secretValidator.validate(event.secret)
            if (error == SecretError.Incomplete) {
                safeDispatch(Message.SecretErrorChanged(null))
                safeForward(Action.CheckSecretLength(event.secret))
            } else {
                safeDispatch(Message.SecretErrorChanged(error))
            }
            safeDispatch(Message.SaveEnabledChanged(validator.validate(state).isEmpty))
        }
    }
}
