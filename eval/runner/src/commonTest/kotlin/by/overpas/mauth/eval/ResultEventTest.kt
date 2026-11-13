package by.overpas.mauth.eval

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ResultEventTest {

    private val sut = List<JsonObject>::result

    @Test
    fun `the result is the result event of the transcript`() {
        val expected = JsonObject(
            mapOf("type" to JsonPrimitive("result"), "duration_ms" to JsonPrimitive(10)),
        )
        val events = """
            {"type":"system","subtype":"init"}
            {"type":"assistant","message":{"content":[]}}
            {"type":"result","duration_ms":10}
        """.trimIndent().events()

        val result = sut(events)

        assertEquals(expected, result)
    }

    @Test
    fun `a transcript with no result event has no result`() {
        val events = """{"type":"system","subtype":"init"}""".events()

        val result = sut(events)

        assertNull(result)
    }
}
