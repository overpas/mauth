package by.overpas.notes.core.db

import app.cash.sqldelight.db.SqlDriver

internal expect class DriverFactory {

    fun create(): SqlDriver
}
