package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

interface CameraAccessComponent {

    val state: StateFlow<CameraAccessState>

    fun onStepDismiss()

    fun onUseCameraClick()

    fun onResult(isGranted: Boolean)

    fun onOpenSettingsClick()

    fun onEnterManuallyClick()

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            store: Store<
                CameraAccessStore.Intent,
                CameraAccessStore.State,
                CameraAccessStore.Label,
                >,
        ): CameraAccessComponent
    }
}

@AssistedInject
internal class DefaultCameraAccessComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val store: Store<
        CameraAccessStore.Intent,
        CameraAccessStore.State,
        CameraAccessStore.Label,
        >,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : CameraAccessComponent,
    ComponentContext by componentContext {

    override val state: StateFlow<CameraAccessState> =
        store.stateFlow
            .map { storeState ->
                CameraAccessState(
                    step = storeState.step,
                    isAccessRequested = storeState.isAccessRequested,
                )
            }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = CameraAccessState(),
            )

    override fun onStepDismiss() {
        store.accept(CameraAccessStore.Intent.OnStepDismiss)
    }

    override fun onUseCameraClick() {
        store.accept(CameraAccessStore.Intent.OnUseCameraClick)
    }

    override fun onResult(isGranted: Boolean) {
        store.accept(CameraAccessStore.Intent.OnAccessResult(isGranted))
    }

    override fun onOpenSettingsClick() {
        store.accept(CameraAccessStore.Intent.OnOpenSettingsClick)
    }

    override fun onEnterManuallyClick() {
        store.accept(CameraAccessStore.Intent.OnEnterManuallyClick)
    }

    @AssistedFactory
    internal abstract class Factory : CameraAccessComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            store: Store<
                CameraAccessStore.Intent,
                CameraAccessStore.State,
                CameraAccessStore.Label,
                >,
        ): DefaultCameraAccessComponent
    }
}
