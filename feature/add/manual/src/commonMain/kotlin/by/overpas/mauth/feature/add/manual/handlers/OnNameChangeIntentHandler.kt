package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.NameValidator
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnNameChangeIntentHandler(
    private val nameValidator: NameValidator,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnNameChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnNameChange) {
        launch {
            val newName = event.name
            safeDispatch(Message.NameChanged(newName))
            val error = nameValidator.validate(newName)
            safeDispatch(Message.NameErrorChanged(error))
        }
    }
}
