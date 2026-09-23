package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.feature.main.menu.di.MainMenuAppDependencies
import by.overpas.mauth.feature.main.menu.di.MainMenuRootDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher

internal class FakeMainMenuAppDependencies(
    override val mainDispatcher: CoroutineDispatcher,
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
) : MainMenuAppDependencies

internal class FakeMainMenuRootDependencies(override val navigator: MainMenuNavigator = FakeMainMenuNavigator()) :
    MainMenuRootDependencies

internal class FakeMainMenuNavigator : MainMenuNavigator {

    var isNavigateToAddManuallyCalled = false

    override fun navigateToAddManually() {
        isNavigateToAddManuallyCalled = true
    }
}
