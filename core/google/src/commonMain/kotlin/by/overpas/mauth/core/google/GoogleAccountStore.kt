package by.overpas.mauth.core.google

import kotlinx.coroutines.flow.Flow

interface GoogleAccountStore {

    val email: Flow<String?>

    suspend fun save(email: String)

    suspend fun clear()
}
