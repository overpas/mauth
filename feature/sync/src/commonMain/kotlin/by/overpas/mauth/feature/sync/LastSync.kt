package by.overpas.mauth.feature.sync

import kotlin.time.Instant

sealed interface LastSync {

    data class Recent(
        val time: Instant,
        val now: Instant,
    ) : LastSync

    data class Today(val time: String) : LastSync

    data class Date(
        val date: String,
        val time: String,
    ) : LastSync
}
