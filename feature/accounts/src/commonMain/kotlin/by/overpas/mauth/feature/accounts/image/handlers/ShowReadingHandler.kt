package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private val READING_SHOWN_DELAY = 300.milliseconds

@Inject
internal class ShowReadingHandler :
    ActionHandler<State, Message, Action, Label, Action.ShowReading> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.ShowReading,
    ) {
        launch {
            delay(READING_SHOWN_DELAY)
            safeDispatch(Message.ReadingShown(event.id))
        }
    }
}
