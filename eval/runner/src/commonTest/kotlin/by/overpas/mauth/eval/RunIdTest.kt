package by.overpas.mauth.eval

import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class RunIdTest {

    private val sut = LocalDateTime::toRunId

    @Test
    fun `run id is the zero padded date and time`() {
        val dateTime = LocalDateTime(
            year = 2026,
            month = 9,
            day = 8,
            hour = 7,
            minute = 5,
            second = 3,
        )

        val runId = sut(dateTime)

        assertEquals("2026-09-08_07-05-03", runId)
    }
}
