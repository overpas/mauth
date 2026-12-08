package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class LoadAccountsHandler(
    private val otpDb: OtpDb,
    private val encoder: GoogleMigrationEncoder,
) : ActionHandler<State, Message, Action, Label, Action.Load> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Load,
    ) {
        launch {
            val accounts = otpDb.getAll().map { info ->
                ExportAccount(
                    id = info.id,
                    issuer = info.issuer,
                    name = info.name,
                    config = info.config,
                    isTransferExportable = encoder.isExportable(info.config),
                )
            }
            safeDispatch(Message.AccountsLoaded(accounts))
        }
    }
}
