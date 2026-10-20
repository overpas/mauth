package by.overpas.mauth.feature.accounts.add

import by.overpas.mauth.feature.accounts.di.AccountsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object AccountAddStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            Message.MenuOpened -> copy(isMenuOpen = true)
            Message.MenuClosed -> copy(isMenuOpen = false)
            is Message.SheetShown -> copy(sheet = message.sheet)
            Message.SheetClosed -> copy(sheet = null)
            Message.CameraAccessRequested -> copy(isCameraAccessRequested = true)
            Message.CameraAccessAnswered -> copy(isCameraAccessRequested = false)
        }
    }

    internal sealed interface Intent {

        data object OnAddButtonClick : Intent

        data object OnAddMenuDismiss : Intent

        data object OnScanClick : Intent

        data object OnEnterManuallyClick : Intent

        data object OnCameraSheetDismiss : Intent

        data object OnUseCameraClick : Intent

        data class OnCameraAccessResult(val isGranted: Boolean) : Intent

        data object OnOpenSettingsClick : Intent
    }

    internal sealed interface Message {

        data object MenuOpened : Message

        data object MenuClosed : Message

        data class SheetShown(val sheet: AddSheet) : Message

        data object SheetClosed : Message

        data object CameraAccessRequested : Message

        data object CameraAccessAnswered : Message
    }

    internal sealed interface Label {

        data object NavigateToAddManually : Label

        data object OpenScanner : Label
    }

    internal data class State(
        val isMenuOpen: Boolean = false,
        val sheet: AddSheet? = null,
        val isCameraAccessRequested: Boolean = false,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AccountAddExecutorFactory,
    ) : AccountAddStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountAddStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
