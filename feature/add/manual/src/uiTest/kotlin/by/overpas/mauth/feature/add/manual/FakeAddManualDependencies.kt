package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.feature.add.manual.di.AddManualDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeAddManualDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
    override val otpDb: OtpDb = FakeOtpDb(),
    override val idGenerator: IdGenerator = FakeIdGenerator(),
) : AddManualDependencies

class FakeOtpDb(
    val otpInfos: MutableList<OtpInfo> = mutableListOf(),
) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> =
        flow { emit(otpInfos) }

    override suspend fun getAll(): List<OtpInfo> =
        otpInfos

    override suspend fun insert(otpInfo: OtpInfo): Long {
        otpInfos += otpInfo
        return 1L
    }
}

class FakeIdGenerator(
    private val id: String = "test_id",
) : IdGenerator {

    override fun generate(): String =
        id
}
