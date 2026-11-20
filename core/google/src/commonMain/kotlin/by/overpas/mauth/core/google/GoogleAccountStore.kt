package by.overpas.mauth.core.google

interface GoogleAccountStore {

    suspend fun email(): String?

    suspend fun save(email: String)

    suspend fun clear()
}
