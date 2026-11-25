package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError

interface SyncSwitch {

    suspend fun isOn(): Boolean

    suspend fun turnOn(account: GoogleAccount)

    suspend fun turnOff(reason: SyncError? = null)
}
