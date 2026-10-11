package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeOtpDb(entries: List<OtpInfo> = emptyList()) : OtpDb {

    private val entries = entries.toMutableList()

    private val insertsRejected = MutableStateFlow(false)

    val otpInfos: List<OtpInfo>
        get() = entries

    fun rejectInserts() {
        insertsRejected.value = true
    }

    override fun all(): Flow<List<OtpInfo>> =
        flow { emit(entries) }

    override suspend fun getAll(): List<OtpInfo> =
        entries

    override suspend fun insert(otpInfo: OtpInfo): Long {
        check(!insertsRejected.value) { "insert rejected" }
        entries += otpInfo
        return 1L
    }

    override suspend fun update(otpInfo: OtpInfo) {
        val index = entries.indexOfFirst { entry -> entry.id == otpInfo.id }
        if (index >= 0) {
            entries[index] = otpInfo
        }
    }

    override suspend fun delete(id: String) =
        Unit
}
