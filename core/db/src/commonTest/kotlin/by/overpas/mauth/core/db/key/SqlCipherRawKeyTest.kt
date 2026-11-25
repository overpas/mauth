package by.overpas.mauth.core.db.key

import kotlin.test.Test
import kotlin.test.assertEquals

class SqlCipherRawKeyTest {

    private val sut = byteArrayOf(0x00, 0x1F, 0x7A, -0x01)

    @Test
    fun `bytes formatted as sqlcipher raw key`() {
        val expected = SqlCipherRawKey("x'001F7AFF'")

        val key = sut.toSqlCipherRawKey()

        assertEquals(expected, key)
    }
}
