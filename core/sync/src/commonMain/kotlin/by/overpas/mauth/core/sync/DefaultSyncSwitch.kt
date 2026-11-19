package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(AppScope::class)
internal class DefaultSyncSwitch(
    private val accountStore: GoogleAccountStore,
    private val signIn: GoogleSignIn,
    private val statusStore: SyncStatusStore,
) : SyncSwitch {

    override val isOn: Boolean
        get() = accountStore.email.value != null

    override fun turnOn(email: String) {
        statusStore.clear()
        accountStore.save(email)
    }

    override suspend fun turnOff() {
        signIn.clear()
        accountStore.clear()
        statusStore.clear()
    }
}
