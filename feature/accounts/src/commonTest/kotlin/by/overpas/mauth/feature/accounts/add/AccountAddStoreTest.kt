package by.overpas.mauth.feature.accounts.add

import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountAddStoreTest {

    private val sut = AccountAddStore.reducer

    @Test
    fun `menu opens`() {
        val state = State()
        val expected = State(isMenuOpen = true)

        val actual = sut(state, Message.MenuOpened)

        assertEquals(expected, actual)
    }

    @Test
    fun `menu closes`() {
        val state = State(isMenuOpen = true)
        val expected = State(isMenuOpen = false)

        val actual = sut(state, Message.MenuClosed)

        assertEquals(expected, actual)
    }
}
