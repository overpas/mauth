package by.overpas.mauth.main

import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

internal class FakeMainFlowDependencies(
    override val mainFlowChildFactory: MainFlowChildFactory<Config> =
        FakeDefaultMainFlowChildFactory.create(),
) : MainFlowDependencies {

    override val storeFactory: StoreFactory = DefaultStoreFactory()

    @OptIn(ExperimentalCoroutinesApi::class)
    override val mainDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()
}
