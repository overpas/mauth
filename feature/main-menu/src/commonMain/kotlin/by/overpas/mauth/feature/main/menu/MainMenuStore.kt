package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.feature.main.menu.di.MainMenuScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object MainMenuStore {

    sealed interface Intent {

        data object OnAddClicked : Intent
    }

    sealed interface Label {

        data object OnNavigateToAddManually : Label
    }

    @Inject
    @ContributesBinding(MainMenuScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: MainMenuExecutorFactory,
    ) : MainMenuStoreFactory {

        override fun create(): Store<Intent, Unit, Label> =
            storeFactory.create(
                name = "MainMenuStore",
                initialState = Unit,
                executorFactory = executorFactory,
            )
    }
}
