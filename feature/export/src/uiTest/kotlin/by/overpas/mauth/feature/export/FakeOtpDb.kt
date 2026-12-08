package by.overpas.mauth.feature.export

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeOtpDb(entries: List<OtpInfo> = emptyList()) : OtpDb {

    val otpInfos: List<OtpInfo>
        field = entries.toMutableList()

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
        val isNew = otpInfos.none { entry -> entry.config.secret == info.config.secret }
        if (isNew) {
            otpInfos += info
        }
        return isNew
    }

    override suspend fun insertAll(otpInfos: List<OtpInfo>) {
        this.otpInfos += otpInfos
    }

    override suspend fun update(otpInfo: OtpInfo) =
        Unit

    override suspend fun delete(id: String) =
        Unit
}
