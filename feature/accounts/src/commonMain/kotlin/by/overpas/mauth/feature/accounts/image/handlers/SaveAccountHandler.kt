package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import by.overpas.mauth.feature.accounts.image.ImageProblem
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class SaveAccountHandler(
    private val otpDb: OtpDb,
    private val idGenerator: IdGenerator,
) : ActionHandler<State, Message, Action, Label, Action.Save> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Save,
    ) {
        launch {
            val account = event.account
            val info = OtpInfo(
                id = idGenerator.generate(),
                name = account.name,
                issuer = account.issuer,
                config = account.config,
            )
            if (otpDb.insertIfNewSecret(info)) {
                safeDispatch(Message.ReadingFinished)
                safePublish(Label.AccountAdded(info.id))
            } else {
                safeDispatch(
                    Message.ReadingFailed(ImageProblem.Duplicate(account.issuer, account.name)),
                )
            }
        }
    }
}
