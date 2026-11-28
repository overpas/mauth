package by.overpas.mauth.core.google.account

import by.overpas.mauth.core.arch.di.IoDispatcher
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private const val EMAIL_KEY = "google_account_email"

@Inject
@SingleIn(AppScope::class)
internal class SettingsGoogleAccountStore(
    settings: Lazy<Settings>,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : GoogleAccountStore {

    private val settings: Settings by settings

    override suspend fun read(): GoogleAccount? =
        withContext(ioDispatcher) { settings.getStringOrNull(EMAIL_KEY)?.let(::GoogleAccount) }

    override suspend fun save(account: GoogleAccount) {
        withContext(ioDispatcher) { settings.putString(EMAIL_KEY, account.email) }
    }

    override suspend fun clear() {
        withContext(ioDispatcher) { settings.remove(EMAIL_KEY) }
    }
}
