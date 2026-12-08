package by.overpas.mauth.feature.edit

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeOtpDb(entries: List<OtpInfo> = emptyList()) : OtpDb {

    private val updatesRejected = MutableStateFlow(false)

    val otpInfos: List<OtpInfo>
        field = entries.toMutableList()

    fun rejectUpdates() {
        updatesRejected.value = true
    }

    fun removeAll() {
        otpInfos.clear()
    }

    override fun all(): Flow<List<OtpInfo>> =
        flow { emit(otpInfos) }

    override suspend fun getAll(): List<OtpInfo> =
        otpInfos.toList()

    override suspend fun get(id: String): OtpInfo? =
        otpInfos.find { entry -> entry.id == id }

    override suspend fun hasSecret(secret: Secret): Boolean =
        otpInfos.any { entry -> entry.config.secret == secret }

    override suspend fun insert(otpInfo: OtpInfo): Long {
        otpInfos += otpInfo
        return 1L
    }

    override suspend fun insertIfNewSecret(info: OtpInfo): Boolean {
        otpInfos += info
        return true
    }

    override suspend fun insertAll(otpInfos: List<OtpInfo>) {
        this.otpInfos += otpInfos
    }

    override suspend fun update(otpInfo: OtpInfo) {
        check(!updatesRejected.value) { "update rejected" }
        val index = otpInfos.indexOfFirst { entry -> entry.id == otpInfo.id }
        if (index >= 0) {
            otpInfos[index] = otpInfo
        }
    }

    override suspend fun delete(id: String) {
        otpInfos.removeAll { entry -> entry.id == id }
    }
}
