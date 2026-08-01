package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.arch.mvi.ActionHandler
import by.overpass.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.CommonOtpGenerator
import by.overpass.mauth.feature.otp.OtpStore.Action
import by.overpass.mauth.feature.otp.OtpStore.Message
import by.overpass.mauth.feature.otp.OtpStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class ComputeOtpHandler(
    private val otpDb: OtpDb,
    private val otpGenerator: CommonOtpGenerator,
) : ActionHandler<State, Message, Action, Nothing, Action.ComputeOtp> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(event: Action.ComputeOtp) {
        launch {
            otpDb.getAll()
                .firstOrNull()
                ?.config
                ?.let(otpGenerator::generate)
                ?.let { otp ->
                    postDispatch(Message.OtpUpdated(otp))
                }
        }
    }
}
