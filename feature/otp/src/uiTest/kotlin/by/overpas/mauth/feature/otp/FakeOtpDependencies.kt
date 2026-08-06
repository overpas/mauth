package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.CommonOtpGenerator
import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.feature.otp.di.OtpDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val otpDb: OtpDb = FakeOtpDb(),
    override val otpGenerator: CommonOtpGenerator = FakeOtpGenerator(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
) : OtpDependencies

class FakeOtpGenerator(
    private val otp: String = "123456",
) : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String =
        otp
}

class FakeOtpDb(
    private val entries: List<OtpInfo> = emptyList(),
) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> =
        flowOf(entries)

    override suspend fun getAll(): List<OtpInfo> =
        entries

    override suspend fun insert(otpInfo: OtpInfo): Long =
        entries.size.toLong()
}
