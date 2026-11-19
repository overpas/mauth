package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.SyncStatusStore
import by.overpas.mauth.feature.sync.toggle.LastSyncMapper
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Inject
internal class ObserveHandler(
    private val accountStore: GoogleAccountStore,
    private val statusStore: SyncStatusStore,
    private val lastSyncMapper: LastSyncMapper,
    private val currentTime: () -> Instant,
) : ActionHandler<State, Message, Action, Label, Action.Observe> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Observe,
    ) {
        launch {
            accountStore.email.collect { email -> safeDispatch(Message.AccountChanged(email)) }
        }
        launch {
            val ticks = flow {
                while (true) {
                    emit(Unit)
                    delay(1.minutes)
                }
            }
            combine(statusStore.status, ticks) { status, _ -> status }
                .collect { status ->
                    val now = currentTime()
                    safeDispatch(
                        Message.StatusChanged(
                            status = status,
                            lastSync = status.lastSync?.let { time ->
                                lastSyncMapper.map(
                                    time,
                                    now,
                                )
                            },
                        ),
                    )
                }
        }
    }
}
