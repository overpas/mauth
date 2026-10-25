package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.camera.access.handlers.OnAccessResultHandler
import by.overpas.mauth.core.camera.access.handlers.OnEnterManuallyClickHandler
import by.overpas.mauth.core.camera.access.handlers.OnOpenSettingsClickHandler
import by.overpas.mauth.core.camera.access.handlers.OnScanClickHandler
import by.overpas.mauth.core.camera.access.handlers.OnSheetDismissHandler
import by.overpas.mauth.core.camera.access.handlers.OnUseCameraClickHandler
import by.overpas.mauth.core.platform.CameraAccess
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

object CameraAccessStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.SheetShown -> copy(sheet = message.sheet)
            Message.SheetClosed -> copy(sheet = null)
            Message.AccessRequested -> copy(isAccessRequested = true)
            Message.AccessAnswered -> copy(isAccessRequested = false)
            is Message.RequestKeyChanged -> copy(requestKey = message.requestKey)
        }
    }

    sealed interface Intent {

        data class OnScanClick(val requestKey: String) : Intent

        data object OnSheetDismiss : Intent

        data object OnUseCameraClick : Intent

        data class OnAccessResult(val isGranted: Boolean) : Intent

        data object OnOpenSettingsClick : Intent

        data object OnEnterManuallyClick : Intent
    }

    internal sealed interface Message {

        data class SheetShown(val sheet: CameraAccessSheet) : Message

        data object SheetClosed : Message

        data object AccessRequested : Message

        data object AccessAnswered : Message

        data class RequestKeyChanged(val requestKey: String) : Message
    }

    sealed interface Label {

        data class AccessGranted(val requestKey: String) : Label

        data object NavigateToAddManually : Label
    }

    data class State(
        val sheet: CameraAccessSheet? = null,
        val isAccessRequested: Boolean = false,
        val requestKey: String? = null,
    )

    @Inject
    class Factory(
        private val storeFactory: StoreFactory,
        private val cameraAccess: CameraAccess,
        @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    ) : CameraAccessStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = CameraAccessStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = CameraAccessExecutorFactory(
                    computationDispatcher = computationDispatcher,
                    mainDispatcher = mainDispatcher,
                    intentHandlers = mapOf(
                        Intent.OnScanClick::class to OnScanClickHandler(cameraAccess),
                        Intent.OnSheetDismiss::class to OnSheetDismissHandler(),
                        Intent.OnUseCameraClick::class to OnUseCameraClickHandler(cameraAccess),
                        Intent.OnAccessResult::class to OnAccessResultHandler(),
                        Intent.OnOpenSettingsClick::class to OnOpenSettingsClickHandler(cameraAccess),
                        Intent.OnEnterManuallyClick::class to OnEnterManuallyClickHandler(),
                    ),
                ),
                reducer = reducer,
            )
    }
}
