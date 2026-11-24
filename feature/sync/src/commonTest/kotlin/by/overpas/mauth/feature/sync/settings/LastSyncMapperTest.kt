package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.feature.sync.LastSync
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class LastSyncMapperTest {

    private val sut = LastSyncMapper()
    private val now = Instant.parse("2026-11-19T14:05:00Z")

    @Test
    fun `a sync under an hour ago is recent`() {
        val expected = LastSync.Recent(
            time = Instant.parse("2026-11-19T13:05:01Z"),
            now = now,
        )

        val actual = sut.map(
            lastSync = Instant.parse("2026-11-19T13:05:01Z"),
            now = now,
            zone = TimeZone.UTC,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync an hour ago on the same day is today`() {
        val expected = LastSync.Today(LocalTime(hour = 13, minute = 5))

        val actual = sut.map(lastSync = now - 1.hours, now = now, zone = TimeZone.UTC)

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync on another day is earlier`() {
        val expected = LastSync.Earlier(LocalDateTime.parse("2026-11-03T09:07"))

        val actual = sut.map(
            lastSync = Instant.parse("2026-11-03T09:07:00Z"),
            now = now,
            zone = TimeZone.UTC,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `the day is the day of the time zone`() {
        val expected = LastSync.Earlier(LocalDateTime.parse("2026-11-19T23:30"))

        val actual = sut.map(
            lastSync = Instant.parse("2026-11-19T20:30:00Z"),
            now = Instant.parse("2026-11-19T21:30:00Z"),
            zone = TimeZone.of("Europe/Minsk"),
        )

        assertEquals(expected, actual)
    }
}
