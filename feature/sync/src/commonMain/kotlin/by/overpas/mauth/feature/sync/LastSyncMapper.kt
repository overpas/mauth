package by.overpas.mauth.feature.sync

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

internal fun Instant.toLastSync(
    now: Instant,
    zone: TimeZone = TimeZone.currentSystemDefault(),
): LastSync {
    val dateTime = toLocalDateTime(zone)
    return when {
        now - this < 60.minutes -> LastSync.Recent(time = this, now = now)
        dateTime.date == now.toLocalDateTime(zone).date -> LastSync.Today(dateTime.time)
        else -> LastSync.Earlier(dateTime)
    }
}
