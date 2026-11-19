package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.feature.sync.LastSync
import dev.zacsweers.metro.Inject
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private const val TIME_DIGITS = 2
private const val MONTH_LETTERS = 3

@Inject
internal class LastSyncMapper {

    fun map(
        lastSync: Instant,
        now: Instant,
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): LastSync {
        val elapsed = now - lastSync
        val local = lastSync.toLocalDateTime(zone)
        val time = "${local.hour.toString().padStart(TIME_DIGITS, '0')}:" +
            local.minute.toString().padStart(TIME_DIGITS, '0')
        return when {
            elapsed < 1.minutes -> LastSync.JustNow
            elapsed < 60.minutes -> LastSync.MinutesAgo(elapsed.inWholeMinutes.toInt())
            local.date == now.toLocalDateTime(zone).date -> LastSync.Today(time)
            else -> LastSync.Date(date = "${local.day} ${local.month.shortName()}", time = time)
        }
    }

    private fun Month.shortName(): String =
        name.take(MONTH_LETTERS).lowercase().replaceFirstChar(Char::uppercase)
}
