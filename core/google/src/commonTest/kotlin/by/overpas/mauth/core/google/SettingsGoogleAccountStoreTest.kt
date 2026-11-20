package by.overpas.mauth.core.google

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SettingsGoogleAccountStoreTest {

    private val settings = MapSettings()

    @Test
    fun `a saved email is kept and read again`() =
        runTest {
            val sut = settingsGoogleAccountStore(settings)
            val expected = "user@example.com" to "user@example.com"

            sut.save("user@example.com")
            val actual = sut.email() to settingsGoogleAccountStore(settings).email()

            assertEquals(expected, actual)
        }

    @Test
    fun `a cleared email is gone`() =
        runTest {
            val sut = settingsGoogleAccountStore(settings)
            sut.save("user@example.com")
            val expected = null to null

            sut.clear()
            val actual = sut.email() to settingsGoogleAccountStore(settings).email()

            assertEquals(expected, actual)
        }

    @Test
    fun `a new store has no email`() =
        runTest {
            val sut = settingsGoogleAccountStore(settings)

            val actual = sut.email()

            assertEquals(null, actual)
        }
}
