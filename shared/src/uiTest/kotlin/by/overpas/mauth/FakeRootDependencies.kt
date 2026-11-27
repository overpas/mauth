package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.di.LockChildBuilder
import by.overpas.mauth.di.RootDependencies
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class)
internal class FakeRootDependencies(
    override val rootChildFactory: RootChildFactory<DefaultRootComponent.Config> =
        FakeDefaultRootChildFactory.create(),
    override val appLock: AppLock = FakeAppLock(),
    override val lockChildBuilder: LockChildBuilder =
        LockChildBuilder { _, _ -> RootComponent.LockChild(FakeLockScreenComponent()) },
) : RootDependencies {

    override val mainDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()
}
