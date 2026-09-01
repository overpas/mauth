package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.feature.add.manual.di.AddManualAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualRootDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeAddManualAppDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
    override val otpDb: OtpDb = FakeOtpDb(),
    override val idGenerator: IdGenerator = FakeIdGenerator(),
) : AddManualAppDependencies

class FakeAddManualRootDependencies(
    override val addManualNavigator: AddManualNavigator = FakeAddManualNavigator(),
) : AddManualRootDependencies

class FakeAddManualNavigator : AddManualNavigator {

    var navigateToMainMenuCalled = false

    override fun navigateToMainMenu() {
        navigateToMainMenuCalled = true
    }
}

class FakeOtpDb(
    entries: List<OtpInfo> = emptyList(),
) : OtpDb {

    private val entries = entries.toMutableList()

    val otpInfos: List<OtpInfo>
        get() = entries

    override fun all(): Flow<List<OtpInfo>> =
        flow { emit(entries) }

    override suspend fun getAll(): List<OtpInfo> =
        entries

    override suspend fun insert(otpInfo: OtpInfo): Long {
        entries += otpInfo
        return 1L
    }
}

class FakeIdGenerator(
    private val id: String = "test_id",
) : IdGenerator {

    override fun generate(): String =
        id
}
