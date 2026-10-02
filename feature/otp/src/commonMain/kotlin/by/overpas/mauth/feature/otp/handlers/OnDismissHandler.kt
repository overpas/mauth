package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnDismissHandler : IntentHandler<State, Message, Nothing, Nothing, Intent.OnDismiss> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Nothing>.handle(event: Intent.OnDismiss) {
        dispatch(Message.Closed)
    }
}
