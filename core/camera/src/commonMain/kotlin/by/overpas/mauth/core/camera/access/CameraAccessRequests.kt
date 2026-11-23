package by.overpas.mauth.core.camera.access

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface CameraAccessRequests {

    val outcomes: Flow<CameraAccessOutcome>

    fun request(requestKey: String)

    fun interface Factory {

        fun create(
            store: Store<
                CameraAccessStore.Intent,
                CameraAccessStore.State,
                CameraAccessStore.Label,
                >,
        ): CameraAccessRequests
    }
}

@AssistedInject
internal class DefaultCameraAccessRequests(
    @Assisted
    private val store: Store<
        CameraAccessStore.Intent,
        CameraAccessStore.State,
        CameraAccessStore.Label,
        >,
) : CameraAccessRequests {

    override val outcomes: Flow<CameraAccessOutcome> =
        store.labels.map { label ->
            when (label) {
                is CameraAccessStore.Label.AccessGranted -> {
                    CameraAccessOutcome.Granted(label.requestKey)
                }

                CameraAccessStore.Label.NavigateToAddManually -> {
                    CameraAccessOutcome.EnterManually
                }
            }
        }

    override fun request(requestKey: String) {
        store.accept(CameraAccessStore.Intent.OnScanClick(requestKey))
    }

    @AssistedFactory
    internal abstract class Factory : CameraAccessRequests.Factory {

        abstract override fun create(
            store: Store<
                CameraAccessStore.Intent,
                CameraAccessStore.State,
                CameraAccessStore.Label,
                >,
        ): DefaultCameraAccessRequests
    }
}
