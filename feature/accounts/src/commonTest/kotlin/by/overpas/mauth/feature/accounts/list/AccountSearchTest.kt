package by.overpas.mauth.feature.accounts.list

import kotlin.test.Test
import kotlin.test.assertEquals

class AccountSearchTest {

    private val sut: (List<AccountItem>, String) -> List<AccountItem> = List<AccountItem>::search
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
    private val noIssuerItem = AccountItem(
        id = "plain-id",
        issuer = null,
        name = "plain-user",
        code = "111222",
        kind = AccountItem.Kind.Hotp(counter = 1L),
    )

    @Test
    fun `an account is found by a part of its issuer`() {
        val items = listOf(githubItem, vpnItem)
        val expected = listOf(githubItem)

        val actual = sut(items, "hub")

        assertEquals(expected, actual)
    }

    @Test
    fun `an account is found by a part of its name`() {
        val items = listOf(githubItem, vpnItem)
        val expected = listOf(vpnItem)

        val actual = sut(items, "an")

        assertEquals(expected, actual)
    }

    @Test
    fun `letter case does not matter`() {
        val items = listOf(githubItem, vpnItem)
        val expected = listOf(githubItem)

        val actual = sut(items, "GITHUB")

        assertEquals(expected, actual)
    }

    @Test
    fun `spaces at the start and the end of the text are ignored`() {
        val items = listOf(githubItem, vpnItem)
        val expected = listOf(githubItem)

        val actual = sut(items, "  github  ")

        assertEquals(expected, actual)
    }

    @Test
    fun `a blank text finds all accounts`() {
        val items = listOf(githubItem, vpnItem)
        val expected = listOf(githubItem, vpnItem)

        val actual = sut(items, "   ")

        assertEquals(expected, actual)
    }

    @Test
    fun `an account without an issuer is found by its name`() {
        val items = listOf(githubItem, noIssuerItem)
        val expected = listOf(noIssuerItem)

        val actual = sut(items, "plain")

        assertEquals(expected, actual)
    }

    @Test
    fun `nothing is found when no account contains the text`() {
        val items = listOf(githubItem, vpnItem)
        val expected = emptyList<AccountItem>()

        val actual = sut(items, "zzz")

        assertEquals(expected, actual)
    }

    @Test
    fun `found accounts keep their order`() {
        val items = listOf(vpnItem, githubItem, noIssuerItem)
        val expected = listOf(vpnItem, githubItem)

        val actual = sut(items, "o")

        assertEquals(expected, actual)
    }

    @Test
    fun `the code of an account is not searched`() {
        val items = listOf(githubItem, vpnItem)
        val expected = emptyList<AccountItem>()

        val actual = sut(items, "482913")

        assertEquals(expected, actual)
    }
}
