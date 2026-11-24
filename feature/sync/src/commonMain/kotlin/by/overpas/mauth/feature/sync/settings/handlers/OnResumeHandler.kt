package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch
import kotlin.time.Instant

@Inject
internal class OnResumeHandler(
    private val syncOverviewReader: SyncOverviewReader,
    private val currentTime: () -> Instant,
) : IntentHandler<State, Message, Action, Label, Intent.OnResume> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnResume,
    ) {
        launch {
            safeDispatch(Message.OverviewLoaded(syncOverviewReader.read(), currentTime()))
        }
    }
}
