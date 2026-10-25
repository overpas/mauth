package by.overpas.mauth.core.camera.access

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds

@BindingContainer
interface CameraAccessBindings {

    @Binds
    val CameraAccessStore.Factory.bind: CameraAccessStoreFactory
}
