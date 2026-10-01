package by.overpas.mauth.core.db

import kotlin.test.Test
import kotlin.test.assertEquals

class SqlCipherKeyTest {

    private val sut = byteArrayOf(0x00, 0x1F, 0x7A, -0x01)

    @Test
    fun `bytes formatted as sqlcipher raw key`() {
        val key = sut.toSqlCipherRawKey()

        assertEquals("x'001F7AFF'", key)
    }
}
