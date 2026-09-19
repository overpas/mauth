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
internal class OnAdditionalPropertiesClickHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnAdditionalPropertiesClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnAdditionalPropertiesClick,
    ) {
        launch {
            safeDispatch(Message.ToggleAdditionalProperties)
        }
    }
}
