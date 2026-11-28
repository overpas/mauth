package by.overpas.mauth.feature.accounts.menu

import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountMenuStoreTest {

    private val sut = AccountMenuStore.reducer

    @Test
    fun `opening the menu remembers its account`() {
        val state = State()
        val expected = State(menuAccountId = "id")

        val actual = sut(state, Message.MenuOpened(accountId = "id"))

        assertEquals(expected, actual)
    }

    @Test
    fun `opening the confirmation closes the menu`() {
        val state = State(menuAccountId = "id")
        val expected = State(menuAccountId = null, confirmationAccountId = "id")

        val actual = sut(state, Message.ConfirmationOpened(accountId = "id"))

        assertEquals(expected, actual)
    }
}
