package by.overpas.mauth.feature.accounts.list

import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountListStoreTest {

    private val sut = AccountListStore.reducer
    private val githubItem = AccountItem(
        id = "github-id",
        issuer = "GitHub",
        name = "octocat@example.com",
        code = "482913",
        kind = AccountItem.Kind.Totp(secondsLeft = 18, periodSeconds = 30),
    )
    private val vpnItem = AccountItem(
        id = "vpn-id",
        issuer = "Office VPN",
        name = "ana",
        code = "640285",
        kind = AccountItem.Kind.Hotp(counter = 12L),
    )

    @Test
    fun `an empty accounts update marks the store as loaded`() {
        val state = State()
        val expected = State(items = emptyList(), isLoaded = true)

        val actual = sut(state, Message.AccountsUpdated(items = emptyList()))

        assertEquals(expected, actual)
    }

    @Test
    fun `an accounts update without a query finds all accounts`() {
        val state = State()
        val expected = State(
            items = listOf(githubItem, vpnItem),
            foundItems = listOf(githubItem, vpnItem),
            isLoaded = true,
        )

        val actual = sut(state, Message.AccountsUpdated(items = listOf(githubItem, vpnItem)))

        assertEquals(expected, actual)
    }

    @Test
    fun `an accounts update with a query finds the matching accounts`() {
        val state = State(query = "git")
        val expected = State(
            items = listOf(githubItem, vpnItem),
            query = "git",
            foundItems = listOf(githubItem),
            isLoaded = true,
        )

        val actual = sut(state, Message.AccountsUpdated(items = listOf(githubItem, vpnItem)))

        assertEquals(expected, actual)
    }

    @Test
    fun `a query change finds the matching accounts`() {
        val state = State(items = listOf(githubItem, vpnItem), foundItems = listOf(githubItem, vpnItem))
        val expected = State(
            items = listOf(githubItem, vpnItem),
            query = "vpn",
            foundItems = listOf(vpnItem),
        )

        val actual = sut(state, Message.SearchQueryChanged(query = "vpn"))

        assertEquals(expected, actual)
    }

    @Test
    fun `an empty query change finds all accounts again`() {
        val state = State(items = listOf(githubItem, vpnItem), query = "vpn", foundItems = listOf(vpnItem))
        val expected = State(
            items = listOf(githubItem, vpnItem),
            query = "",
            foundItems = listOf(githubItem, vpnItem),
        )

        val actual = sut(state, Message.SearchQueryChanged(query = ""))

        assertEquals(expected, actual)
    }
}
