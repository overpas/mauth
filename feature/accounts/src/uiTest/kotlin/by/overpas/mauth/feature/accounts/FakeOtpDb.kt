package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

class FakeOtpDb(
    entries: List<OtpInfo> = emptyList(),
    private val isUpdateFailing: Boolean = false,
    private val isEmitting: Boolean = true,
) : OtpDb {

    private val entriesFlow = MutableStateFlow(entries)

    val currentEntries: List<OtpInfo>
        get() = entriesFlow.value

    fun replaceAll(entries: List<OtpInfo>) {
        entriesFlow.value = entries
    }

    override fun all(): Flow<List<OtpInfo>> =
        if (isEmitting) entriesFlow else emptyFlow()

    override suspend fun getAll(): List<OtpInfo> =
        entriesFlow.value

    override suspend fun get(id: String): OtpInfo? =
        entriesFlow.value.find { entry -> entry.id == id }

    override suspend fun hasSecret(secret: Secret): Boolean =
        entriesFlow.value.any { entry -> entry.config.secret == secret }

    override suspend fun insert(otpInfo: OtpInfo): Long {
        entriesFlow.value += otpInfo
        return entriesFlow.value.size.toLong()
    }

    override suspend fun insertIfNewSecret(info: OtpInfo): Boolean {
        val isNew = entriesFlow.value.none { entry -> entry.config.secret == info.config.secret }
        if (isNew) {
            entriesFlow.value += info
        }
        return isNew
    }

    override suspend fun insertAll(otpInfos: List<OtpInfo>) {
        entriesFlow.value += otpInfos
    }

    override suspend fun update(otpInfo: OtpInfo) {
        check(!isUpdateFailing) { "update failed" }
        entriesFlow.value =
            entriesFlow.value.map { entry -> if (entry.id == otpInfo.id) otpInfo else entry }
    }

    override suspend fun delete(id: String) {
        entriesFlow.value = entriesFlow.value.filterNot { entry -> entry.id == id }
    }
}
