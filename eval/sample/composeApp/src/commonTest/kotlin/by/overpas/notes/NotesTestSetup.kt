package by.overpas.notes

import app.cash.sqldelight.db.SqlDriver

expect open class NotesTestSetup() {

    fun testDriver(): SqlDriver
}
