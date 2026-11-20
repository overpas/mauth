package by.overpas.mauth.core.google

import com.russhwolf.settings.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

private const val EMAIL_KEY = "google_account_email"

internal class SettingsGoogleAccountStore(
    private val settings: Lazy<Settings>,
    private val ioDispatcher: CoroutineDispatcher,
) : GoogleAccountStore {

    private val saved = MutableStateFlow<SavedEmail?>(null)

    override val email: Flow<String?> =
        saved
            .onStart { if (saved.value == null) saved.compareAndSet(null, SavedEmail(read())) }
            .filterNotNull()
            .map { saved -> saved.value }
            .distinctUntilChanged()

    override suspend fun save(email: String) {
        withContext(ioDispatcher) { settings.value.putString(EMAIL_KEY, email) }
        saved.value = SavedEmail(email)
    }

    override suspend fun clear() {
        withContext(ioDispatcher) { settings.value.remove(EMAIL_KEY) }
        saved.value = SavedEmail(null)
    }

    private suspend fun read(): String? =
        withContext(ioDispatcher) { settings.value.getStringOrNull(EMAIL_KEY) }
}
