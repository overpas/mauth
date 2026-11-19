package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeGoogleAccountStore(initialEmail: String? = null) : GoogleAccountStore {

    override val email: StateFlow<String?>
        field = MutableStateFlow(initialEmail)

    override fun save(email: String) {
        this.email.value = email
    }

    override fun clear() {
        email.value = null
    }
}
