package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.feature.main.menu.di.MainMenuDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher

internal class FakeMainMenuDependencies(
    override val mainDispatcher: CoroutineDispatcher,
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val navigator: MainMenuNavigator = FakeMainMenuNavigator(),
) : MainMenuDependencies

internal class FakeMainMenuNavigator : MainMenuNavigator {

    var navigateToAddManuallyCalled = false

    override fun navigateToAddManually() {
        navigateToAddManuallyCalled = true
    }
}
