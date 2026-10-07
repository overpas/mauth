package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

class FakeOtpDb(
    entries: List<OtpInfo> = emptyList(),
    private val isUpdateFailing: Boolean = false,
    private val isEmitting: Boolean = true,
) : OtpDb {

    private val entriesFlow = MutableStateFlow(entries)

    fun replaceAll(entries: List<OtpInfo>) {
        entriesFlow.value = entries
    }

    override fun all(): Flow<List<OtpInfo>> =
        if (isEmitting) entriesFlow else emptyFlow()

    override suspend fun getAll(): List<OtpInfo> =
        entriesFlow.value

    override suspend fun insert(otpInfo: OtpInfo): Long =
        entriesFlow.value.size.toLong()

    override suspend fun update(otpInfo: OtpInfo) {
        check(!isUpdateFailing) { "update failed" }
        entriesFlow.value = entriesFlow.value.map { entry -> if (entry.id == otpInfo.id) otpInfo else entry }
    }

    override suspend fun delete(id: String) {
        entriesFlow.value = entriesFlow.value.filterNot { entry -> entry.id == id }
    }
}
