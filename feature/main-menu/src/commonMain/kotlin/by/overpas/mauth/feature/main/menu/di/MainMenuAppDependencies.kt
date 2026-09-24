package by.overpas.mauth.feature.main.menu.di

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface MainMenuAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher
}
