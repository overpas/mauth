package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleAccountStore

internal class FakeGoogleAccountStore(private var saved: GoogleAccount? = null) :
    GoogleAccountStore {

    override suspend fun read(): GoogleAccount? =
        saved

    override suspend fun save(account: GoogleAccount) {
        saved = account
    }

    override suspend fun clear() {
        saved = null
    }
}
