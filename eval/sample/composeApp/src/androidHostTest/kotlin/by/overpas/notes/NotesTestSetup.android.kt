package by.overpas.notes

import androidx.test.core.app.ApplicationProvider
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import by.overpas.notes.db.NotesDatabase

actual open class NotesTestSetup actual constructor() {

    actual fun testDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = NotesDatabase.Schema,
            context = ApplicationProvider.getApplicationContext(),
            name = null,
        )
}
