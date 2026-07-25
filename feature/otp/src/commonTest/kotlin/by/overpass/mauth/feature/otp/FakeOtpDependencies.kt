package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import by.overpass.mauth.core.otp.OtpInfo
import by.overpass.mauth.feature.otp.di.OtpDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val otpDb: OtpDb = FakeOtpDb(),
    override val hOtpGenerator: OtpGenerator<HotpConfig> = FakeOtpGenerator(),
) : OtpDependencies

class FakeOtpGenerator(
    private val otp: String = "123456",
) : OtpGenerator<HotpConfig> {

    override fun generate(config: HotpConfig): String = otp
}

class FakeOtpDb(
    private val entries: List<OtpInfo> = emptyList(),
) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> = flowOf(entries)

    override suspend fun getAll(): List<OtpInfo> = entries

    override suspend fun insert(otpInfo: OtpInfo): Long = entries.size.toLong()
}
