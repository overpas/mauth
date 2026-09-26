package by.overpas.notes

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import by.overpas.notes.db.NotesDatabase

actual open class NotesTestSetup actual constructor() {

    actual fun testDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = NotesDatabase.Schema,
            name = "test.db",
            onConfiguration = { it.copy(inMemory = true) },
        )
}
