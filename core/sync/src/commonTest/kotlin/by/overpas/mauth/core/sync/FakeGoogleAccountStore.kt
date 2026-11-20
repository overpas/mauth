package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeGoogleAccountStore(initial: String? = null) : GoogleAccountStore {

    override val email: Flow<String?>
        field = MutableStateFlow(initial)

    override suspend fun save(email: String) {
        this.email.value = email
    }

    override suspend fun clear() {
        email.value = null
    }
}
