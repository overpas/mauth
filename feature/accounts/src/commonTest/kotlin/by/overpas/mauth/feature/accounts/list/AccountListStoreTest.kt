package by.overpas.mauth.feature.accounts.list

import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
            hasAccounts = true,
        )

        val actual = sut(state, Message.AccountsUpdated(items = listOf(githubItem, vpnItem)))

        assertEquals(expected, actual)
    }

    @Test
    fun `an accounts update with a query finds the matching accounts`() {
        val state = State(query = "git", trimmedQuery = "git")
        val expected = State(
            items = listOf(githubItem, vpnItem),
            query = "git",
            trimmedQuery = "git",
            foundItems = listOf(githubItem),
            isLoaded = true,
            hasAccounts = true,
            isSearching = true,
        )

        val actual = sut(state, Message.AccountsUpdated(items = listOf(githubItem, vpnItem)))

        assertEquals(expected, actual)
    }

    @Test
    fun `a query change finds the matching accounts`() {
        val state = State(
            items = listOf(githubItem, vpnItem),
            foundItems = listOf(githubItem, vpnItem),
            hasAccounts = true,
        )
        val expected = State(
            items = listOf(githubItem, vpnItem),
            query = "vpn",
            trimmedQuery = "vpn",
            foundItems = listOf(vpnItem),
            hasAccounts = true,
            isSearching = true,
        )

        val actual = sut(state, Message.SearchQueryChanged(query = "vpn"))

        assertEquals(expected, actual)
    }

    @Test
    fun `an empty query change finds all accounts again`() {
        val state = State(
            items = listOf(githubItem, vpnItem),
            query = "vpn",
            trimmedQuery = "vpn",
            foundItems = listOf(vpnItem),
            hasAccounts = true,
            isSearching = true,
        )
        val expected = State(
            items = listOf(githubItem, vpnItem),
            query = "",
            foundItems = listOf(githubItem, vpnItem),
            hasAccounts = true,
        )

        val actual = sut(state, Message.SearchQueryChanged(query = ""))

        assertEquals(expected, actual)
    }

    @Test
    fun `an accounts update marks the store as having accounts`() {
        val state = State()

        val actual = sut(state, Message.AccountsUpdated(items = listOf(githubItem)))

        assertTrue(actual.hasAccounts)
    }

    @Test
    fun `an accounts update with a query marks the store as searching`() {
        val state = State(query = "git", trimmedQuery = "git")

        val actual = sut(state, Message.AccountsUpdated(items = listOf(githubItem, vpnItem)))

        assertTrue(actual.isSearching)
    }

    @Test
    fun `an empty accounts update with a query does not mark the store as searching`() {
        val state = State(query = "git", trimmedQuery = "git")

        val actual = sut(state, Message.AccountsUpdated(items = emptyList()))

        assertFalse(actual.isSearching)
    }

    @Test
    fun `a query change marks the store as searching`() {
        val state = State(
            items = listOf(githubItem, vpnItem),
            foundItems = listOf(githubItem, vpnItem),
        )

        val actual = sut(state, Message.SearchQueryChanged(query = "git"))

        assertTrue(actual.isSearching)
    }

    @Test
    fun `a blank query change does not mark the store as searching`() {
        val state = State(
            items = listOf(githubItem, vpnItem),
            foundItems = listOf(githubItem, vpnItem),
        )

        val actual = sut(state, Message.SearchQueryChanged(query = "  "))

        assertFalse(actual.isSearching)
    }

    @Test
    fun `a query change without accounts does not mark the store as searching`() {
        val state = State(isLoaded = true)

        val actual = sut(state, Message.SearchQueryChanged(query = "git"))

        assertFalse(actual.isSearching)
    }

    @Test
    fun `a query change keeps the trimmed query`() {
        val state = State(
            items = listOf(githubItem, vpnItem),
            foundItems = listOf(githubItem, vpnItem),
        )
        val expected = "zzz"

        val actual = sut(state, Message.SearchQueryChanged(query = "  zzz "))

        assertEquals(expected, actual.trimmedQuery)
    }
}
