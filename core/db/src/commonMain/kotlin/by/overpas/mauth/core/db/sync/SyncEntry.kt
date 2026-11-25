package by.overpas.mauth.core.db.sync

import by.overpas.mauth.core.otp.OtpInfo

data class SyncEntry(
    val info: OtpInfo,
    val updatedAt: Long,
)
