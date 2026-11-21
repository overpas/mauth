package by.overpas.mauth.core.google

import com.russhwolf.settings.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private const val EMAIL_KEY = "google_account_email"

internal class SettingsGoogleAccountStore(
    settings: Lazy<Settings>,
    private val ioDispatcher: CoroutineDispatcher,
) : GoogleAccountStore {

    private val settings: Settings by settings

    override suspend fun email(): String? =
        withContext(ioDispatcher) { settings.getStringOrNull(EMAIL_KEY) }

    override suspend fun save(email: String) {
        withContext(ioDispatcher) { settings.putString(EMAIL_KEY, email) }
    }

    override suspend fun clear() {
        withContext(ioDispatcher) { settings.remove(EMAIL_KEY) }
    }
}
