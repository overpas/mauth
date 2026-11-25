package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError

internal class FakeSyncSwitch(private val isTurnedOn: Boolean) : SyncSwitch {

    val turnOffReasons = mutableListOf<SyncError?>()

    override suspend fun isOn(): Boolean =
        isTurnedOn

    override suspend fun turnOn(account: GoogleAccount) =
        Unit

    override suspend fun turnOff(reason: SyncError?) {
        turnOffReasons += reason
    }
}
