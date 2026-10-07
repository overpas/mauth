package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.feature.otp.OtpStore.Action
import by.overpas.mauth.feature.otp.OtpStore.Message
import by.overpas.mauth.feature.otp.OtpStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
internal class ComputeOtpHandler(
    private val otpDb: OtpDb,
    private val otpGenerator: RefreshingOtpGenerator,
) : ActionHandler<State, Message, Action, Nothing, Action.ComputeOtp> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(event: Action.ComputeOtp) {
        launch {
            otpDb.all()
                .flatMapLatest(::otpItems)
                .collect { otpItems ->
                    safeDispatch(Message.OtpsUpdated(otpItems))
                }
        }
    }

    private fun otpItems(otpInfos: List<OtpInfo>): Flow<List<OtpItem>> =
        if (otpInfos.isEmpty()) {
            flowOf(emptyList())
        } else {
            combine(
                otpInfos.map { otpInfo ->
                    otpGenerator.generate(otpInfo.config)
                        .map { generated -> OtpItem(id = otpInfo.id, code = generated.code) }
                },
            ) { items -> items.toList() }
        }
}
