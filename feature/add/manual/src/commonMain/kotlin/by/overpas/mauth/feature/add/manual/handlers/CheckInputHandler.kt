package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.normalizeSecret
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class CheckInputHandler(private val validator: AddManualValidator) :
    ActionHandler<State, Message, Action, Label, Action.CheckInput> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.CheckInput,
    ) {
        launch {
            val current = state
            safeDispatch(
                Message.InputChecked(
                    isSaveEnabled = validator.isValid(name = current.name, secret = current.secret),
                    isRequiredInputMissing = current.name.isBlank() ||
                        current.secret.normalizeSecret().isEmpty(),
                ),
            )
        }
    }
}
