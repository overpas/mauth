package by.overpas.mauth.lock

import by.overpas.mauth.FakeAppLock
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.lock.RootLockStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

internal class RootLockStoreFactoryTest {

    @Test
    fun `initial state is hidden while locked before the store starts`() {
        val sut = rootLockStoreTestFactory(FakeAppLock(AppLockState.Locked))
        val expected = State(isAppHidden = true)

        val actual = sut.create(autoInit = false).state

        assertEquals(expected, actual)
    }

    @Test
    fun `initial state is hidden while checking before the store starts`() {
        val sut = rootLockStoreTestFactory(FakeAppLock(AppLockState.Checking))
        val expected = State(isAppHidden = true)

        val actual = sut.create(autoInit = false).state

        assertEquals(expected, actual)
    }

    @Test
    fun `initial state is not hidden while unlocked before the store starts`() {
        val sut = rootLockStoreTestFactory(FakeAppLock(AppLockState.Unlocked))
        val expected = State(isAppHidden = false)

        val actual = sut.create(autoInit = false).state

        assertEquals(expected, actual)
    }

    @Test
    fun `state follows the app lock as it changes`() {
        val appLock = FakeAppLock(AppLockState.Unlocked)
        val sut = rootLockStoreTestFactory(appLock).create(autoInit = true)
        val expected = listOf(false, true, false)

        val isHiddenInitially = sut.state.isAppHidden
        appLock.lock()
        val isHiddenWhileLocked = sut.state.isAppHidden
        appLock.unlock()
        val isHiddenWhileUnlocked = sut.state.isAppHidden
        val actual = listOf(isHiddenInitially, isHiddenWhileLocked, isHiddenWhileUnlocked)

        assertEquals(expected, actual)
    }
}
