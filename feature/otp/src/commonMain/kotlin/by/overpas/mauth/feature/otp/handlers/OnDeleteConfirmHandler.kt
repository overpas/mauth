package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnDeleteConfirmHandler(private val otpDb: OtpDb) :
    IntentHandler<State, Message, Nothing, Nothing, Intent.OnDeleteConfirm> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Nothing>.handle(event: Intent.OnDeleteConfirm) {
        val current = state
        if (current is State.Confirmation) {
            dispatch(Message.Closed)
            launch {
                otpDb.delete(current.otpId)
            }
        }
    }
}
