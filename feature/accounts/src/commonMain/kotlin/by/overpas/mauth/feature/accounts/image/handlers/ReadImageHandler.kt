package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.qrimage.QrImageReader
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import by.overpas.mauth.feature.accounts.image.ImageProblem
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class ReadImageHandler(private val qrImageReader: QrImageReader) :
    ActionHandler<State, Message, Action, Label, Action.Read> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Read,
    ) {
        launch {
            when (val result = qrImageReader.read(event.image)) {
                QrImageReadResult.Unreadable -> safeDispatch(
                    Message.ReadingFailed(ImageProblem.Unreadable),
                )

                QrImageReadResult.NoCode -> safeDispatch(Message.ReadingFailed(ImageProblem.NoCode))

                is QrImageReadResult.Codes -> safeForward(Action.FindAccount(result.texts))
            }
        }
    }
}
