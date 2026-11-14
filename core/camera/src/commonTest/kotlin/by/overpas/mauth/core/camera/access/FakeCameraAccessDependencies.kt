package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.platform.CameraAccess
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher

internal class FakeCameraAccessDependencies(
    override val cameraAccess: CameraAccess,
    override val mainDispatcher: CoroutineDispatcher,
    override val computationDispatcher: CoroutineDispatcher,
) : TestCameraAccessDependencies {

    override val storeFactory: StoreFactory = DefaultStoreFactory()
}
