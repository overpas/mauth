package by.overpas.mauth.e2e

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.ExternalResource

private const val DATABASE_NAME = "otp_entries.db"

class EmptyDatabaseRule : ExternalResource() {

    override fun before() {
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase(DATABASE_NAME)
    }
}
