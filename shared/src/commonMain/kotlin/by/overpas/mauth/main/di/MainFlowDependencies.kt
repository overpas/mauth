package by.overpas.mauth.main.di

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.main.MainFlowChildFactory
import by.overpas.mauth.main.MainFlowNavigationStore
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

internal interface MainFlowDependencies {

    val mainFlowChildFactory: MainFlowChildFactory<MainFlowNavigationStore.Config>

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher
}
