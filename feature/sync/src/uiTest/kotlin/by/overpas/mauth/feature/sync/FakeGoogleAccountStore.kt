package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeGoogleAccountStore(initialEmail: String? = null) : GoogleAccountStore {

    override val email: Flow<String?>
        field = MutableStateFlow(initialEmail)

    override suspend fun save(email: String) {
        this.email.value = email
    }

    override suspend fun clear() {
        email.value = null
    }
}
