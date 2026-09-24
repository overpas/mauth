package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.feature.main.menu.di.MainMenuAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher

internal class FakeMainMenuAppDependencies(
    override val mainDispatcher: CoroutineDispatcher,
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
) : MainMenuAppDependencies
