package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Inject
internal class OnImportClickHandler(
    private val otpDb: OtpDb,
    private val idGenerator: IdGenerator,
) : IntentHandler<State, Message, Action, Label, Intent.OnImportClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnImportClick,
    ) {
        val current = state
        val accounts = current.review?.fresh.orEmpty()
            .filter { account -> account.key in current.tickedKeys }
        if (!current.isImporting && accounts.isNotEmpty()) {
            dispatch(Message.ImportStarted)
            launch {
                val infos = accounts.map { reviewAccount ->
                    OtpInfo(
                        id = idGenerator.generate(),
                        name = reviewAccount.account.name,
                        issuer = reviewAccount.account.issuer,
                        config = reviewAccount.account.config,
                    )
                }
                flow { emit(otpDb.insertAll(infos)) }
                    .catch { safeDispatch(Message.ImportFailed) }
                    .collect { safePublish(Label.Imported(infos.size)) }
            }
        }
    }
}
