package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.NameValidator
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnNameChangeHandler(
    private val nameValidator: NameValidator,
    private val validator: AddManualValidator,
) : IntentHandler<State, Message, Action, Label, Intent.OnNameChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnNameChange) {
        launch {
            safeDispatch(Message.NameChanged(event.name))
            safeDispatch(Message.NameErrorChanged(nameValidator.validate(event.name)))
            safeDispatch(Message.SaveEnabledChanged(validator.validate(state).isEmpty))
        }
    }
}
