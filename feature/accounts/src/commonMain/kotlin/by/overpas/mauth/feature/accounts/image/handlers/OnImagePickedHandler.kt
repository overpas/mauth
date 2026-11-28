package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Intent
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnImagePickedHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnImagePicked> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnImagePicked,
    ) {
        dispatch(Message.PickerAnswered)
        event.image?.let { image ->
            val readingId = state.readingId + 1
            dispatch(Message.ReadingStarted(readingId))
            forward(Action.ShowReading(readingId))
            forward(Action.Read(image))
        }
    }
}
