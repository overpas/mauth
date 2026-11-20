package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.sync.SyncRunner
import by.overpas.mauth.core.sync.SyncSwitch
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import dev.zacsweers.metro.Inject

@Inject
internal class SignInCompletion(
    private val syncSwitch: SyncSwitch,
    private val syncRunner: SyncRunner,
    private val loader: SyncStateLoader,
) {

    suspend fun complete(
        result: Result<String>,
        dispatch: suspend (Message) -> Unit,
    ) {
        dispatch(Message.AccessRefusedChanged(isRefused = result.isFailure))
        result.onSuccess { email ->
            syncSwitch.turnOn(email)
            loader.load().forEach { message -> dispatch(message) }
            syncRunner.run()
            loader.load().forEach { message -> dispatch(message) }
        }
    }
}
