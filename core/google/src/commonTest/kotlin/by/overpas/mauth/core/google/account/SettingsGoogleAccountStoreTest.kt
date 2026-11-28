package by.overpas.mauth.core.google.account

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SettingsGoogleAccountStoreTest {

    private val account = GoogleAccount("user@example.com")
    private val settings = MapSettings()

    @Test
    fun `a saved email is kept and read again`() =
        runTest {
            val sut = settingsGoogleAccountStore(settings)
            val expected = account to account

            sut.save(account)
            val actual = sut.read() to settingsGoogleAccountStore(settings).read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a cleared email is gone`() =
        runTest {
            val sut = settingsGoogleAccountStore(settings)
            sut.save(account)
            val expected = null to null

            sut.clear()
            val actual = sut.read() to settingsGoogleAccountStore(settings).read()

            assertEquals(expected, actual)
        }

    @Test
    fun `a new store has no email`() =
        runTest {
            val sut = settingsGoogleAccountStore(settings)

            val actual = sut.read()

            assertEquals(null, actual)
        }
}
