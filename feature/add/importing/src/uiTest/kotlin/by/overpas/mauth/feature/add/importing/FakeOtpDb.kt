package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeOtpDb(entries: List<OtpInfo> = emptyList()) : OtpDb {

    private val insertsRejected = MutableStateFlow(false)
    private val lookupsRejected = MutableStateFlow(false)

    val otpInfos: List<OtpInfo>
        field = entries.toMutableList()

    fun add(otpInfo: OtpInfo) {
        otpInfos += otpInfo
    }

    fun rejectInserts() {
        insertsRejected.value = true
    }

    fun rejectLookups() {
        lookupsRejected.value = true
    }

    override fun all(): Flow<List<OtpInfo>> =
        flow { emit(otpInfos) }

    override suspend fun getAll(): List<OtpInfo> =
        otpInfos

    override suspend fun get(id: String): OtpInfo? =
        otpInfos.find { entry -> entry.id == id }

    override suspend fun hasSecret(secret: Secret): Boolean {
        check(!lookupsRejected.value) { "lookup rejected" }
        return otpInfos.any { entry -> entry.config.secret == secret }
    }

    override suspend fun insert(otpInfo: OtpInfo): Long {
        check(!insertsRejected.value) { "insert rejected" }
        otpInfos += otpInfo
        return 1L
    }

    override suspend fun insertIfNewSecret(info: OtpInfo): Boolean {
        check(!insertsRejected.value) { "insert rejected" }
        val isNew = otpInfos.none { entry -> entry.config.secret == info.config.secret }
        if (isNew) {
            otpInfos += info
        }
        return isNew
    }

    override suspend fun insertAll(otpInfos: List<OtpInfo>) {
        check(!insertsRejected.value) { "insert rejected" }
        this.otpInfos += otpInfos
    }

    override suspend fun update(otpInfo: OtpInfo) {
        val index = otpInfos.indexOfFirst { entry -> entry.id == otpInfo.id }
        if (index >= 0) {
            otpInfos[index] = otpInfo
        }
    }

    override suspend fun delete(id: String) =
        Unit
}
