package by.overpass.mauth.core.db

import app.cash.sqldelight.db.SqlDriver

internal expect class DriverFactory {

    fun create(): SqlDriver
}
