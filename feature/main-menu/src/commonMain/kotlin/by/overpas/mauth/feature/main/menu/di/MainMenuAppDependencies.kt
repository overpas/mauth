package by.overpas.mauth.feature.main.menu.di

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.main.menu.MainMenuNavigator
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface MainMenuAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher
}

interface MainMenuRootDependencies {

    val navigator: MainMenuNavigator
}
