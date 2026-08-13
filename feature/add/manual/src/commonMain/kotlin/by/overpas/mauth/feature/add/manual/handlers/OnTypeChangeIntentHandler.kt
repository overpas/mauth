package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnTypeChangeIntentHandler : IntentHandler<State, Message, Nothing, Nothing, Intent.OnTypeChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Nothing>.handle(event: Intent.OnTypeChange) {
        launch {
            safeDispatch(Message.TypeChanged(event.type))
        }
    }
}
