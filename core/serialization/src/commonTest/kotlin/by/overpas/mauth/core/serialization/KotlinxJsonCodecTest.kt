package by.overpas.mauth.core.serialization

import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class KotlinxJsonCodecTest {

    private val sut: JsonCodec = KotlinxJsonCodec()

    @Test
    fun `encoded value is decoded back`() {
        val expected = Sample(name = "mAuth", count = 3)

        val actual = sut.decode<Sample>(sut.encode(expected)).getOrNull()

        assertEquals(expected, actual)
    }

    @Test
    fun `unknown keys are ignored`() {
        val expected = Sample(name = "mAuth", count = 3)

        val actual = sut.decode<Sample>("""{"name":"mAuth","count":3,"extra":true}""").getOrNull()

        assertEquals(expected, actual)
    }

    @Test
    fun `malformed text gives a failure`() {
        val actual = sut.decode<Sample>("{not json")

        assertTrue(actual.isFailure)
    }

    @Test
    fun `text of another shape gives a failure`() {
        val actual = sut.decode<Sample>("""{"name":"mAuth"}""")

        assertTrue(actual.isFailure)
    }

    @Test
    fun `explicit serializer encodes and decodes`() {
        val expected = Sample(name = "mAuth", count = 3)

        val text = sut.encode(Sample.serializer(), expected)
        val actual = sut.decode(Sample.serializer(), text).getOrNull()

        assertEquals(expected, actual)
    }

    @Serializable
    private data class Sample(
        val name: String,
        val count: Int,
    )
}
