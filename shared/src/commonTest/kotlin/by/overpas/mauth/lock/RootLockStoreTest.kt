package by.overpas.mauth.lock

import by.overpas.mauth.lock.RootLockStore.Message
import by.overpas.mauth.lock.RootLockStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

internal class RootLockStoreTest {

    private val sut = RootLockStore.reducer

    @Test
    fun `access blocked changes`() {
        val state = State(isAccessBlocked = false)
        val expected = State(isAccessBlocked = true)

        val actual = sut(state, Message.AccessBlockedChanged(isAccessBlocked = true))

        assertEquals(expected, actual)
    }
}
