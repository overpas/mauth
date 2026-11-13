package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import by.overpas.mauth.feature.accounts.image.ImageProblem
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class FindAccountHandler(private val parser: OtpAuthUriParser) :
    ActionHandler<State, Message, Action, Label, Action.FindAccount> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.FindAccount,
    ) {
        launch {
            val account = event.texts
                .firstNotNullOfOrNull { text -> parser.parse(text) as? OtpAuthUriResult.Account }
            if (account == null) {
                safeDispatch(Message.ReadingFailed(ImageProblem.NotAnAccount))
            } else {
                safeForward(Action.Save(account))
            }
        }
    }
}
