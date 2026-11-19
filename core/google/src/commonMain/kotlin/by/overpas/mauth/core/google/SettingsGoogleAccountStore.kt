package by.overpas.mauth.core.google

import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val EMAIL_KEY = "google_account_email"

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class SettingsGoogleAccountStore(private val settings: Settings) : GoogleAccountStore {

    override val email: StateFlow<String?>
        field = MutableStateFlow(settings.getStringOrNull(EMAIL_KEY))

    override fun save(email: String) {
        settings.putString(EMAIL_KEY, email)
        this.email.value = email
    }

    override fun clear() {
        settings.remove(EMAIL_KEY)
        email.value = null
    }
}
