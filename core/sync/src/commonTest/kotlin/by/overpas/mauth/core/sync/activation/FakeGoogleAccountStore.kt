package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.GoogleAccountStore

internal class FakeGoogleAccountStore(private var saved: String? = null) : GoogleAccountStore {

    override suspend fun email(): String? =
        saved

    override suspend fun save(email: String) {
        saved = email
    }

    override suspend fun clear() {
        saved = null
    }
}
