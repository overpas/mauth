package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

@Inject
internal data class AccountsDispatchers(
    @MainDispatcher val main: CoroutineDispatcher,
    @ComputationDispatcher val computation: CoroutineDispatcher,
)
