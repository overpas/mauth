package by.overpas.mauth.feature.accounts.list.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.list.AccountItemMapper
import by.overpas.mauth.feature.accounts.list.AccountListStore.Action
import by.overpas.mauth.feature.accounts.list.AccountListStore.Label
import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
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
internal class LoadAccountsHandler(
    private val otpDb: OtpDb,
    private val otpGenerator: RefreshingOtpGenerator,
    private val mapper: AccountItemMapper,
) : ActionHandler<State, Message, Action, Label, Action.Load> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Load,
    ) {
        launch {
            otpDb.all()
                .flatMapLatest(::accountItems)
                .collect { items ->
                    safeDispatch(Message.AccountsUpdated(items))
                }
        }
    }

    private fun accountItems(otpInfos: List<OtpInfo>): Flow<List<AccountItem>> =
        if (otpInfos.isEmpty()) {
            flowOf(emptyList())
        } else {
            combine(
                otpInfos.map { otpInfo ->
                    otpGenerator.generate(otpInfo.config)
                        .map { generated -> mapper.map(otpInfo, generated) }
                },
            ) { items -> items.toList() }
        }
}
