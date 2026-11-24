package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.feature.sync.LastSync
import dev.zacsweers.metro.Inject
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Inject
internal class LastSyncMapper {

    fun map(
        lastSync: Instant,
        now: Instant,
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): LastSync {
        val dateTime = lastSync.toLocalDateTime(zone)
        return when {
            now - lastSync < 60.minutes -> LastSync.Recent(time = lastSync, now = now)
            dateTime.date == now.toLocalDateTime(zone).date -> LastSync.Today(dateTime.time)
            else -> LastSync.Earlier(dateTime)
        }
    }
}
