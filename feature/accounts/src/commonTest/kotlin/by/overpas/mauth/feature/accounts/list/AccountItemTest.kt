package by.overpas.mauth.feature.accounts.list

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AccountItemTest {

    @Test
    fun `title is the issuer`() {
        val sut = AccountItem(
            id = "id",
            issuer = "GitHub",
            name = "octocat@example.com",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "GitHub"

        val actual = sut.title

        assertEquals(expected, actual)
    }

    @Test
    fun `subtitle is the name when an issuer exists`() {
        val sut = AccountItem(
            id = "id",
            issuer = "GitHub",
            name = "octocat@example.com",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "octocat@example.com"

        val actual = sut.subtitle

        assertEquals(expected, actual)
    }

    @Test
    fun `initial is the upper case first letter of the issuer`() {
        val sut = AccountItem(
            id = "id",
            issuer = "github",
            name = "octocat@example.com",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "G"

        val actual = sut.initial

        assertEquals(expected, actual)
    }

    @Test
    fun `title is the name without an issuer`() {
        val sut = AccountItem(
            id = "id",
            issuer = null,
            name = "ana",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "ana"

        val actual = sut.title

        assertEquals(expected, actual)
    }

    @Test
    fun `title is the name for a blank issuer`() {
        val sut = AccountItem(
            id = "id",
            issuer = " ",
            name = "ana",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "ana"

        val actual = sut.title

        assertEquals(expected, actual)
    }

    @Test
    fun `no subtitle without an issuer`() {
        val sut = AccountItem(
            id = "id",
            issuer = null,
            name = "ana",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )

        val actual = sut.subtitle

        assertNull(actual)
    }

    @Test
    fun `initial is the first letter of the name without an issuer`() {
        val sut = AccountItem(
            id = "id",
            issuer = null,
            name = "ana",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "A"

        val actual = sut.initial

        assertEquals(expected, actual)
    }

    @Test
    fun `grouped code splits the code`() {
        val sut = AccountItem(
            id = "id",
            issuer = "GitHub",
            name = "octocat@example.com",
            code = "482913",
            kind = AccountItem.Kind.Hotp(counter = 1L),
        )
        val expected = "482 913"

        val actual = sut.groupedCode

        assertEquals(expected, actual)
    }
}
