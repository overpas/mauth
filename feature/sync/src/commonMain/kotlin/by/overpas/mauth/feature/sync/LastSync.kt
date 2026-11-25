package by.overpas.mauth.feature.sync

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.time.Instant

sealed interface LastSync {

    data class Recent(
        val time: Instant,
        val now: Instant,
    ) : LastSync

    data class Today(val time: LocalTime) : LastSync

    data class Earlier(val dateTime: LocalDateTime) : LastSync
}
