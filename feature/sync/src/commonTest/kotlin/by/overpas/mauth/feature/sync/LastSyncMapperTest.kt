package by.overpas.mauth.feature.sync

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class LastSyncMapperTest {

    private val now = Instant.parse("2026-11-19T14:05:00Z")

    @Test
    fun `a sync under an hour ago is recent`() {
        val sut = Instant.parse("2026-11-19T13:05:01Z")
        val expected = LastSync.Recent(
            time = Instant.parse("2026-11-19T13:05:01Z"),
            now = now,
        )

        val actual = sut.toLastSync(now = now, zone = TimeZone.UTC)

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync an hour ago on the same day is today`() {
        val sut = now - 1.hours
        val expected = LastSync.Today(LocalTime(hour = 13, minute = 5))

        val actual = sut.toLastSync(now = now, zone = TimeZone.UTC)

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync on another day is earlier`() {
        val sut = Instant.parse("2026-11-03T09:07:00Z")
        val expected = LastSync.Earlier(LocalDateTime.parse("2026-11-03T09:07"))

        val actual = sut.toLastSync(now = now, zone = TimeZone.UTC)

        assertEquals(expected, actual)
    }

    @Test
    fun `the day is the day of the time zone`() {
        val sut = Instant.parse("2026-11-19T20:30:00Z")
        val expected = LastSync.Earlier(LocalDateTime.parse("2026-11-19T23:30"))

        val actual = sut.toLastSync(
            now = Instant.parse("2026-11-19T21:30:00Z"),
            zone = TimeZone.of("Europe/Minsk"),
        )

        assertEquals(expected, actual)
    }
}
