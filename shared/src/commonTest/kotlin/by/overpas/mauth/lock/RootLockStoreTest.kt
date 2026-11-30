package by.overpas.mauth.lock

import by.overpas.mauth.lock.RootLockStore.Message
import by.overpas.mauth.lock.RootLockStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

internal class RootLockStoreTest {

    private val sut = RootLockStore.reducer

    @Test
    fun `app hidden changes`() {
        val state = State(isAppHidden = false)
        val expected = State(isAppHidden = true)

        val actual = sut(state, Message.AppHiddenChanged(isAppHidden = true))

        assertEquals(expected, actual)
    }
}
