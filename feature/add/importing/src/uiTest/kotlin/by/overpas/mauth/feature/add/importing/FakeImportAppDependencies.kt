package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.feature.add.importing.di.ImportAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeImportAppDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
    override val otpDb: OtpDb = FakeOtpDb(),
    override val idGenerator: IdGenerator = FakeIdGenerator(),
    override val cameraAccess: CameraAccess = FakeCameraAccess(),
) : ImportAppDependencies
