package by.overpas.mauth.feature.accounts.more

import by.overpas.mauth.core.lock.screen.ScreenLock
import by.overpas.mauth.feature.accounts.di.AccountsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object MoreMenuStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            Message.MenuOpened -> copy(isMenuOpen = true)
            Message.MenuClosed -> copy(isMenuOpen = false)
        }
    }

    internal sealed interface Intent {

        data object OnMoreClick : Intent

        data object OnMoreDismiss : Intent

        data object OnExportClick : Intent

        data object OnSyncClick : Intent

        data object OnAppLockSettingsClick : Intent
    }

    internal sealed interface Message {

        data object MenuOpened : Message

        data object MenuClosed : Message
    }

    internal sealed interface Label {

        data object RequestExportConfirmation : Label

        data object NavigateToGoogleDriveSync : Label

        data object NavigateToAppLockSettings : Label
    }

    internal data class State(
        val isMenuOpen: Boolean = false,
        val isAppLockAvailable: Boolean = false,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: MoreMenuExecutorFactory,
        private val screenLock: ScreenLock,
    ) : MoreMenuStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = MoreMenuStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(isAppLockAvailable = screenLock.isSupported),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
