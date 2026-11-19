package by.overpas.mauth.core.google

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SettingsGoogleAccountStoreTest {

    @Test
    fun `a saved email is kept and read again`() {
        val settings = MapSettings()
        val sut = SettingsGoogleAccountStore(settings)
        val expected = "user@example.com" to "user@example.com"

        sut.save("user@example.com")
        val actual = sut.email.value to SettingsGoogleAccountStore(settings).email.value

        assertEquals(expected, actual)
    }

    @Test
    fun `a cleared email is gone`() {
        val settings = MapSettings()
        val sut = SettingsGoogleAccountStore(settings)
        sut.save("user@example.com")
        val expected = null to null

        sut.clear()
        val actual = sut.email.value to SettingsGoogleAccountStore(settings).email.value

        assertEquals(expected, actual)
    }

    @Test
    fun `a new store has no email`() {
        val sut = SettingsGoogleAccountStore(MapSettings())

        val actual = sut.email.value

        assertEquals(null, actual)
    }
}
