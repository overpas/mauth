package by.overpas.mauth.lock

import by.overpas.mauth.FakeAppLock
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.lock.RootLockStore.Action
import by.overpas.mauth.lock.RootLockStore.State
import by.overpas.mauth.lock.handlers.ObserveAppLockHandler
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class RootLockStoreFactoryTest {

    @Test
    fun `initial state is hidden while locked before the store starts`() {
        val dispatcher = UnconfinedTestDispatcher()
        val appLock = FakeAppLock(AppLockState.Locked)
        val sut = RootLockStore.Factory(
            storeFactory = DefaultStoreFactory(),
            executorFactory = RootLockExecutorFactory(
                mainDispatcher = dispatcher,
                actionHandlers = mapOf(
                    Action.ObserveAppLock::class to ObserveAppLockHandler(appLock),
                ),
            ),
            appLock = appLock,
            mainDispatcher = dispatcher,
        )
        val expected = State(isAccessBlocked = true)

        val actual = sut.create(autoInit = false).state

        assertEquals(expected, actual)
    }

    @Test
    fun `initial state is hidden while checking before the store starts`() {
        val dispatcher = UnconfinedTestDispatcher()
        val appLock = FakeAppLock(AppLockState.Checking)
        val sut = RootLockStore.Factory(
            storeFactory = DefaultStoreFactory(),
            executorFactory = RootLockExecutorFactory(
                mainDispatcher = dispatcher,
                actionHandlers = mapOf(
                    Action.ObserveAppLock::class to ObserveAppLockHandler(appLock),
                ),
            ),
            appLock = appLock,
            mainDispatcher = dispatcher,
        )
        val expected = State(isAccessBlocked = true)

        val actual = sut.create(autoInit = false).state

        assertEquals(expected, actual)
    }

    @Test
    fun `initial state is not hidden while unlocked before the store starts`() {
        val dispatcher = UnconfinedTestDispatcher()
        val appLock = FakeAppLock(AppLockState.Unlocked)
        val sut = RootLockStore.Factory(
            storeFactory = DefaultStoreFactory(),
            executorFactory = RootLockExecutorFactory(
                mainDispatcher = dispatcher,
                actionHandlers = mapOf(
                    Action.ObserveAppLock::class to ObserveAppLockHandler(appLock),
                ),
            ),
            appLock = appLock,
            mainDispatcher = dispatcher,
        )
        val expected = State(isAccessBlocked = false)

        val actual = sut.create(autoInit = false).state

        assertEquals(expected, actual)
    }

    @Test
    fun `state follows the app lock as it changes`() {
        val appLock = FakeAppLock(AppLockState.Unlocked)
        val dispatcher = UnconfinedTestDispatcher()
        val sut = RootLockStore.Factory(
            storeFactory = DefaultStoreFactory(),
            executorFactory = RootLockExecutorFactory(
                mainDispatcher = dispatcher,
                actionHandlers = mapOf(
                    Action.ObserveAppLock::class to ObserveAppLockHandler(appLock),
                ),
            ),
            appLock = appLock,
            mainDispatcher = dispatcher,
        ).create(autoInit = true)
        val expected = listOf(false, true, false)

        val isBlockedInitially = sut.state.isAccessBlocked
        appLock.lock()
        val isBlockedWhileLocked = sut.state.isAccessBlocked
        appLock.unlock()
        val isBlockedWhileUnlocked = sut.state.isAccessBlocked
        val actual = listOf(isBlockedInitially, isBlockedWhileLocked, isBlockedWhileUnlocked)

        assertEquals(expected, actual)
    }
}
