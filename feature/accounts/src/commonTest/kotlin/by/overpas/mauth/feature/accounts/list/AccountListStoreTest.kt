package by.overpas.mauth.feature.accounts.list

import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountListStoreTest {

    private val sut = AccountListStore.reducer

    @Test
    fun `an empty accounts update marks the store as loaded`() {
        val state = State()
        val expected = State(items = emptyList(), isLoaded = true)

        val actual = sut(state, Message.AccountsUpdated(items = emptyList()))

        assertEquals(expected, actual)
    }
}
