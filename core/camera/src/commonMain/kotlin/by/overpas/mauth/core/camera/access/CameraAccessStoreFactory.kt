package by.overpas.mauth.core.camera.access

import com.arkivanov.mvikotlin.core.store.Store

fun interface CameraAccessStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<CameraAccessStore.Intent, CameraAccessStore.State, CameraAccessStore.Label>
}
