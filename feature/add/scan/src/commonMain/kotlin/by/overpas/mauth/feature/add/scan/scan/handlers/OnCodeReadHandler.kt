package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.OtpAuthUriParser
import by.overpas.mauth.core.otp.OtpAuthUriResult
import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnCodeReadHandler(private val parser: OtpAuthUriParser) :
    IntentHandler<State, Message, Action, Label, Intent.OnCodeRead> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnCodeRead,
    ) {
        val current = state
        if (!current.isSaving && event.text != current.lastReadText) {
            dispatch(Message.CodeRead(event.text))
            when (val result = parser.parse(event.text)) {
                OtpAuthUriResult.NotAnAccount -> {
                    dispatch(Message.NoticeShown(ScanNotice.NotAnAccount))
                }

                is OtpAuthUriResult.Account -> {
                    dispatch(Message.SavingStarted)
                    forward(Action.Save(result))
                }
            }
        }
    }
}
