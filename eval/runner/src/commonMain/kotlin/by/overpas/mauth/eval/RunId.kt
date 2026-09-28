package by.overpas.mauth.eval

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format.char

private val runIdFormat = LocalDateTime.Format {
    year()
    char('-')
    monthNumber()
    char('-')
    day()
    char('_')
    hour()
    char('-')
    minute()
    char('-')
    second()
}

internal fun LocalDateTime.toRunId(): String =
    runIdFormat.format(this)
