package by.overpas.mauth.feature.sync

sealed interface LastSync {

    data object JustNow : LastSync

    data class MinutesAgo(val minutes: Int) : LastSync

    data class Today(val time: String) : LastSync

    data class Date(
        val date: String,
        val time: String,
    ) : LastSync
}
