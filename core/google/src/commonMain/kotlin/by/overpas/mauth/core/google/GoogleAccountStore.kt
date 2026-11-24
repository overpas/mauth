package by.overpas.mauth.core.google

interface GoogleAccountStore {

    suspend fun read(): GoogleAccount?

    suspend fun save(account: GoogleAccount)

    suspend fun clear()
}
