package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertContentEquals

internal class LongAsByteArrayTest {

    @Test
    fun `long as byte array`() {
        listOf(
            1234L to byteArrayOf(0, 0, 0, 0, 0, 0, 4, -46),
            0L to byteArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
            42L to byteArrayOf(0, 0, 0, 0, 0, 0, 0, 42),
            45L to byteArrayOf(0, 0, 0, 0, 0, 0, 0, 45),
            128L to byteArrayOf(0, 0, 0, 0, 0, 0, 0, -128),
            Long.MAX_VALUE to byteArrayOf(127, -1, -1, -1, -1, -1, -1, -1),
            Long.MIN_VALUE to byteArrayOf(-128, 0, 0, 0, 0, 0, 0, 0),
        ).forEach { (long, expected) ->
            val sut = Long::asByteArray

            val actual = long.sut()

            assertContentEquals(expected, actual)
        }
    }
}
