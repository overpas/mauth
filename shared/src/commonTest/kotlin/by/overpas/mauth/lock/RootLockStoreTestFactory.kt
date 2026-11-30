package by.overpas.mauth.lock

import by.overpas.mauth.FakeAppLock
import by.overpas.mauth.lock.RootLockStore.Action
import by.overpas.mauth.lock.handlers.ObserveAppLockHandler
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class)
internal fun rootLockStoreTestFactory(appLock: FakeAppLock): RootLockStoreFactory {
    val dispatcher = UnconfinedTestDispatcher()
    return RootLockStore.Factory(
        storeFactory = DefaultStoreFactory(),
        executorFactory = RootLockExecutorFactory(
            computationDispatcher = dispatcher,
            mainDispatcher = dispatcher,
            actionHandlers = mapOf(
                Action.ObserveAppLock::class to ObserveAppLockHandler(appLock),
            ),
        ),
        appLock = appLock,
        mainDispatcher = dispatcher,
    )
}
