package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeGoogleAccountStore(initial: String? = null) : GoogleAccountStore {

    override val email: StateFlow<String?>
        field = MutableStateFlow(initial)

    override fun save(email: String) {
        this.email.value = email
    }

    override fun clear() {
        email.value = null
    }
}
