package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnLongClickHandler : IntentHandler<State, Message, Nothing, Nothing, Intent.OnLongClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Nothing>.handle(event: Intent.OnLongClick) {
        dispatch(Message.MenuOpened(event.otpId))
    }
}
