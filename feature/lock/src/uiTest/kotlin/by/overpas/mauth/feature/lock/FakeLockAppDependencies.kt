package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class)
class FakeLockAppDependencies(
    override val appLock: AppLock = FakeAppLock(),
    override val lockSettings: LockSettings = FakeLockSettings(),
    override val screenLock: ScreenLock = FakeScreenLock(),
) : LockAppDependencies {

    override val mainDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val computationDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val storeFactory: StoreFactory = DefaultStoreFactory()
}
