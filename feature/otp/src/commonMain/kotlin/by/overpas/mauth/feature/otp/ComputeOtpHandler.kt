package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.CommonOtpGenerator
import by.overpas.mauth.feature.otp.OtpStore.Action
import by.overpas.mauth.feature.otp.OtpStore.Message
import by.overpas.mauth.feature.otp.OtpStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class ComputeOtpHandler(
    private val otpDb: OtpDb,
    private val otpGenerator: CommonOtpGenerator,
) : ActionHandler<State, Message, Action, Nothing, Action.ComputeOtp> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(event: Action.ComputeOtp) {
        launch {
            otpDb.all()
                .collect { otpInfos ->
                    otpInfos.firstOrNull()
                        ?.config
                        ?.let(otpGenerator::generate)
                        ?.let { otp ->
                            safeDispatch(Message.OtpUpdated(otp))
                        }
                }
        }
    }
}
