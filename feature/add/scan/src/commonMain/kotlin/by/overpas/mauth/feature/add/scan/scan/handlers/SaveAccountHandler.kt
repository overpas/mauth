package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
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
            flow {
                val isDuplicate = otpDb.hasSecret(account.config.secret)
                if (!isDuplicate) {
                    otpDb.insert(info)
                }
                emit(isDuplicate)
            }
                .catch { safeDispatch(Message.SaveFailed) }
                .collect { isDuplicate ->
                    if (isDuplicate) {
                        safeDispatch(
                            Message.NoticeShown(ScanNotice.Duplicate(account.issuer, account.name)),
                        )
                    } else {
                        safePublish(Label.AccountAdded(info.id))
                    }
                }
        }
    }
}
