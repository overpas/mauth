package by.overpas.mauth.feature.accounts.menu.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Inject
internal class OnNextCodeClickHandler(private val otpDb: OtpDb) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnNextCodeClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnNextCodeClick,
    ) {
        val accountId = state.menuAccountId
        dispatch(Message.MenuClosed)
        if (accountId != null) {
            launch {
                val otpInfo = otpDb.getAll().find { info -> info.id == accountId }
                val config = otpInfo?.config
                if (otpInfo != null && config is HotpConfig) {
                    flow {
                        emit(
                            otpDb.update(
                                otpInfo.copy(config = config.copy(counter = config.counter + 1)),
                            ),
                        )
                    }
                        .catch { }
                        .collect { }
                }
            }
        }
    }
}
