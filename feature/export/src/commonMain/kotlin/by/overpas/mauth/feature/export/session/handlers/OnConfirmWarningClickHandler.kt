package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportCode
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnConfirmWarningClickHandler(private val encoder: GoogleMigrationEncoder) :
    IntentHandler<State, Message, Action, Label, Intent.OnConfirmWarningClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnConfirmWarningClick,
    ) {
        val accounts = state.accounts.filter { account -> account.id in state.tickedIds }
        if (accounts.isNotEmpty()) {
            val texts = encoder.encode(
                accounts.map { account ->
                    GoogleMigrationAccount.Supported(
                        name = account.name,
                        issuer = account.issuer,
                        config = account.config,
                    )
                },
            )
            val counts = accounts.chunked(encoder.accountsPerCode).map(List<ExportAccount>::size)
            dispatch(
                Message.CodesBuilt(
                    texts.zip(
                        counts,
                    ) { text, count -> ExportCode(text = text, accountCount = count) },
                ),
            )
            publish(Label.OpenCodes)
        }
    }
}
