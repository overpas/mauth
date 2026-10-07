package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.AccountsStore.Toast
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountsStoreTest {

    private val sut = AccountsStore.reducer

    @Test
    fun `opening the confirmation closes the menu`() {
        val state = State(menuAccountId = "id")
        val expected = State(menuAccountId = null, confirmationAccountId = "id")

        val actual = sut(state, Message.ConfirmationOpened(accountId = "id"))

        assertEquals(expected, actual)
    }

    @Test
    fun `a shown toast is remembered as the last one`() {
        val state = State()
        val toast = Toast(id = 3L, message = AccountsToast.EditComingSoon)
        val expected = State(toast = toast, lastToastId = 3L)

        val actual = sut(state, Message.ToastShown(toast))

        assertEquals(expected, actual)
    }

    @Test
    fun `hiding the toast with its own id removes it`() {
        val state = State(toast = Toast(id = 3L, message = AccountsToast.EditComingSoon), lastToastId = 3L)
        val expected = State(toast = null, lastToastId = 3L)

        val actual = sut(state, Message.ToastHidden(toastId = 3L))

        assertEquals(expected, actual)
    }

    @Test
    fun `hiding an older toast keeps the newer one`() {
        val state = State(toast = Toast(id = 4L, message = AccountsToast.EditComingSoon), lastToastId = 4L)
        val expected = state

        val actual = sut(state, Message.ToastHidden(toastId = 3L))

        assertEquals(expected, actual)
    }
}
