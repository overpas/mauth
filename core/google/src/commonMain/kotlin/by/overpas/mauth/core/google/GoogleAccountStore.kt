package by.overpas.mauth.core.google

import kotlinx.coroutines.flow.StateFlow

interface GoogleAccountStore {

    val email: StateFlow<String?>

    fun save(email: String)

    fun clear()
}
