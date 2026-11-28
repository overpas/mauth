package by.overpas.mauth.core.db.driver

import app.cash.sqldelight.db.SqlDriver

internal expect class DriverFactory {

    suspend fun create(): SqlDriver
}
