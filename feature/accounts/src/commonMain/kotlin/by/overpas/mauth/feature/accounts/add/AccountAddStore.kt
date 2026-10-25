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
        }
    }

    internal sealed interface Intent {

        data object OnAddButtonClick : Intent

        data object OnAddMenuDismiss : Intent

        data object OnScanClick : Intent

        data object OnEnterManuallyClick : Intent
    }

    internal sealed interface Message {

        data object MenuOpened : Message

        data object MenuClosed : Message
    }

    internal sealed interface Label {

        data object NavigateToAddManually : Label

        data object RequestScan : Label
    }

    internal data class State(val isMenuOpen: Boolean = false)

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
