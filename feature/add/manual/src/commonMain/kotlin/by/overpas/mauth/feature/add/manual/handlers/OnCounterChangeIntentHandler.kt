package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.CounterValidator
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnCounterChangeIntentHandler(
    private val counterValidator: CounterValidator,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnCounterChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnCounterChange) {
        launch {
            val newCounter = event.counter
            safeDispatch(Message.CounterChanged(newCounter))
            val error = counterValidator.validate(newCounter)
            safeDispatch(Message.CounterErrorChanged(error))
        }
    }
}
