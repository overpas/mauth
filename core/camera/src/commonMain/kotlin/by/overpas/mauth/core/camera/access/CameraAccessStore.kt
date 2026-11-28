package by.overpas.mauth.core.camera.access

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.Inject

object CameraAccessStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.StepShown -> copy(step = message.step)
            Message.StepClosed -> copy(step = null)
            Message.AccessRequested -> copy(isAccessRequested = true)
            Message.AccessAnswered -> copy(isAccessRequested = false)
            is Message.RequestKeyChanged -> copy(requestKey = message.requestKey)
        }
    }

    sealed interface Intent {

        data class OnScanClick(val requestKey: String) : Intent

        data object OnStepDismiss : Intent

        data object OnUseCameraClick : Intent

        data class OnAccessResult(val isGranted: Boolean) : Intent

        data object OnOpenSettingsClick : Intent

        data object OnEnterManuallyClick : Intent
    }

    internal sealed interface Message {

        data class StepShown(val step: CameraAccessStep) : Message

        data object StepClosed : Message

        data object AccessRequested : Message

        data object AccessAnswered : Message

        data class RequestKeyChanged(val requestKey: String) : Message
    }

    sealed interface Label {

        data class AccessGranted(val requestKey: String) : Label

        data object NavigateToAddManually : Label
    }

    data class State(
        val step: CameraAccessStep? = null,
        val isAccessRequested: Boolean = false,
        val requestKey: String? = null,
    )

    @Inject
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: CameraAccessExecutorFactory,
    ) : CameraAccessStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = CameraAccessStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
