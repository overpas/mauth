package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.OtpAuthUriEncoder
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportCode
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Way
import dev.zacsweers.metro.Inject

@Inject
internal class OnConfirmWarningClickHandler(
    private val encoder: GoogleMigrationEncoder,
    private val uriEncoder: OtpAuthUriEncoder,
) : IntentHandler<State, Message, Action, Label, Intent.OnConfirmWarningClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnConfirmWarningClick,
    ) {
        val accounts = state.accounts.filter { account -> account.id in state.tickedIds }
        if (accounts.isNotEmpty()) {
            val codes = when (state.way) {
                Way.TransferCodes -> accounts.toExportCodes()

                Way.SingleCodes -> accounts.map { account ->
                    ExportCode(
                        text = uriEncoder.encode(
                            name = account.name,
                            issuer = account.issuer,
                            config = account.config,
                        ),
                        accountCount = 1,
                        account = account,
                    )
                }
            }
            dispatch(Message.CodesBuilt(codes))
        }
    }

    private fun List<ExportAccount>.toExportCodes(): List<ExportCode> =
        encoder.encode(
            map { account ->
                GoogleMigrationAccount.Supported(
                    name = account.name,
                    issuer = account.issuer,
                    config = account.config,
                )
            },
        ).map { code -> ExportCode(text = code.text, accountCount = code.accountCount) }
}
