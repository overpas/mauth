package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.di.LockChildBuilder
import by.overpas.mauth.di.MainChildBuilder
import by.overpas.mauth.di.RootDependencies
import by.overpas.mauth.main.FakeMainFlowDependencies
import by.overpas.mauth.main.di.MainFlowEntryPoint
import by.overpas.mauth.main.di.MainFlowGraph
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class)
internal class FakeRootDependencies(
    mainFlowEntryPointFactory: MainFlowEntryPoint.Factory =
        MainFlowEntryPoint.Factory { componentContext ->
            createGraphFactory<MainFlowGraph.Factory>()
                .create(
                    componentContext = componentContext,
                    mainFlowDependencies = FakeMainFlowDependencies(),
                )
        },
    override val mainChildBuilder: MainChildBuilder =
        MainChildBuilder { componentContext ->
            RootComponent.Child.Main(
                mainFlowEntryPointFactory.create(componentContext).mainFlowComponent,
            )
        },
    override val appLock: AppLock = FakeAppLock(),
    override val lockChildBuilder: LockChildBuilder =
        LockChildBuilder { RootComponent.Child.Lock(FakeLockScreenComponent()) },
) : RootDependencies {

    override val mainDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val storeFactory: StoreFactory = DefaultStoreFactory()
}
