package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.db.OtpEntriesDb
import by.overpass.mauth.core.db.OtpEntryModel
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import by.overpass.mauth.feature.otp.di.OtpDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOtpDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val otpEntriesDb: OtpEntriesDb = FakeOtpEntriesDb(),
    override val hOtpGenerator: OtpGenerator<HotpConfig> = FakeOtpGenerator(),
) : OtpDependencies

class FakeOtpGenerator(
    private val otp: String = "123456",
) : OtpGenerator<HotpConfig> {

    override fun generate(config: HotpConfig): String = otp
}

class FakeOtpEntriesDb(
    private val entries: List<OtpEntryModel> = emptyList(),
) : OtpEntriesDb {

    override fun all(): Flow<List<OtpEntryModel>> = flowOf(entries)

    override suspend fun getAll(): List<OtpEntryModel> = entries

    override suspend fun insert(entry: OtpEntryModel): Long = entries.size.toLong()
}
