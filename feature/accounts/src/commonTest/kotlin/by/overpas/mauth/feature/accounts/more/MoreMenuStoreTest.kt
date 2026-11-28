package by.overpas.mauth.feature.accounts.more

import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Message
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class MoreMenuStoreTest {

    private val sut = MoreMenuStore.reducer

    @Test
    fun `opening the menu marks it open`() {
        val state = State(isMenuOpen = false)
        val expected = State(isMenuOpen = true)

        val actual = sut(state, Message.MenuOpened)

        assertEquals(expected, actual)
    }

    @Test
    fun `closing the menu marks it closed`() {
        val state = State(isMenuOpen = true)
        val expected = State(isMenuOpen = false)

        val actual = sut(state, Message.MenuClosed)

        assertEquals(expected, actual)
    }
}
