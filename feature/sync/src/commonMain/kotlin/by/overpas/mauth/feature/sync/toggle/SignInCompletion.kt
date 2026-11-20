package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.sync.SyncSwitch
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import dev.zacsweers.metro.Inject

@Inject
internal class SignInCompletion(private val syncSwitch: SyncSwitch) {

    suspend fun complete(result: Result<String>): Message.AccessRefusedChanged {
        result.onSuccess { email -> syncSwitch.turnOn(email) }
        return Message.AccessRefusedChanged(isRefused = result.isFailure)
    }
}
