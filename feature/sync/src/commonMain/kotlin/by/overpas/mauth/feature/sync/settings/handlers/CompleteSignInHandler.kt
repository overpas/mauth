package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.core.sync.work.SyncRequester
import by.overpas.mauth.feature.sync.settings.SignInFailure
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch
import kotlin.time.Instant

@Inject
internal class CompleteSignInHandler(
    private val syncSwitch: SyncSwitch,
    private val syncRequester: SyncRequester,
    private val syncOverviewReader: SyncOverviewReader,
    private val currentTime: () -> Instant,
) : ActionHandler<State, Message, Action, Label, Action.CompleteSignIn> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.CompleteSignIn,
    ) {
        val failure = when (event.result.exceptionOrNull()) {
            null -> null
            is GoogleException.NoAccess -> SignInFailure.AccessNotGiven
            else -> SignInFailure.Unknown
        }
        dispatch(Message.SignInFailureChanged(failure))
        event.result.onSuccess { account ->
            launch {
                syncSwitch.turnOn(account)
                safeDispatch(Message.OverviewLoaded(syncOverviewReader.read(), currentTime()))
                syncRequester.runNow()
                safeDispatch(Message.OverviewLoaded(syncOverviewReader.read(), currentTime()))
            }
        }
    }
}
