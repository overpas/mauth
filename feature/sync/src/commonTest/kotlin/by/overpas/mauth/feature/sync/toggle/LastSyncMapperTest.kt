package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.feature.sync.LastSync
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class LastSyncMapperTest {

    private val sut = LastSyncMapper()
    private val now = Instant.parse("2026-11-19T14:05:00Z")

    @Test
    fun `a sync under a minute ago is just now`() {
        val expected = LastSync.JustNow

        val actual = sut.map(lastSync = now - 59.seconds, now = now, zone = TimeZone.UTC)

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync minutes ago counts the whole minutes`() {
        val expected = LastSync.MinutesAgo(5)

        val actual = sut.map(
            lastSync = now - 5.minutes - 30.seconds,
            now = now,
            zone = TimeZone.UTC,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync an hour ago on the same day shows the time`() {
        val expected = LastSync.Today(time = "13:05")

        val actual = sut.map(lastSync = now - 1.hours, now = now, zone = TimeZone.UTC)

        assertEquals(expected, actual)
    }

    @Test
    fun `a sync on another day shows the date and the time`() {
        val expected = LastSync.Date(date = "3 Nov", time = "09:07")

        val actual = sut.map(
            lastSync = Instant.parse("2026-11-03T09:07:00Z"),
            now = now,
            zone = TimeZone.UTC,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `the day is the day of the time zone`() {
        val expected = LastSync.Date(date = "19 Nov", time = "23:30")

        val actual = sut.map(
            lastSync = Instant.parse("2026-11-19T20:30:00Z"),
            now = Instant.parse("2026-11-19T21:30:00Z"),
            zone = TimeZone.of("Europe/Minsk"),
        )

        assertEquals(expected, actual)
    }
}
