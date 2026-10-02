package by.overpas.mauth

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpDb(private val entries: List<OtpInfo> = emptyList()) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> =
        flowOf(entries)

    override suspend fun getAll(): List<OtpInfo> =
        entries

    override suspend fun insert(otpInfo: OtpInfo): Long =
        entries.size.toLong()

    override suspend fun delete(id: String) =
        Unit
}
