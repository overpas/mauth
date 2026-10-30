package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.qrimage.QrImageReader
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import by.overpas.mauth.feature.accounts.image.ImageProblem
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Inject
internal class ReadImageHandler(
    private val qrImageReader: QrImageReader,
    private val parser: OtpAuthUriParser,
    private val otpDb: OtpDb,
    private val idGenerator: IdGenerator,
) : ActionHandler<State, Message, Action, Label, Action.Read> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Action.Read) {
        launch {
            when (val result = qrImageReader.read(event.image)) {
                QrImageReadResult.Unreadable -> {
                    safeDispatch(Message.ReadingFailed(ImageProblem.Unreadable))
                }

                QrImageReadResult.NoCode -> {
                    safeDispatch(Message.ReadingFailed(ImageProblem.NoCode))
                }

                is QrImageReadResult.Codes -> {
                    val account = result.texts
                        .firstNotNullOfOrNull { text -> parser.parse(text) as? OtpAuthUriResult.Account }
                    if (account == null) {
                        safeDispatch(Message.ReadingFailed(ImageProblem.NotAnAccount))
                    } else {
                        val info = OtpInfo(
                            id = idGenerator.generate(),
                            name = account.name,
                            issuer = account.issuer,
                            config = account.config,
                        )
                        flow { emit(otpDb.insertIfNewSecret(info)) }
                            .catch { safeDispatch(Message.ReadingFailed(ImageProblem.SaveFailed)) }
                            .collect { isNew ->
                                if (isNew) {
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
            }
        }
    }
}
