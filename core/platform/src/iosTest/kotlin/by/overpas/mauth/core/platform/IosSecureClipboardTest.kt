package by.overpas.mauth.core.platform

import kotlin.test.Test
import kotlin.test.assertFalse

class IosSecureClipboardTest {

    private val sut = IosSecureClipboard()

    @Test
    fun `the app shows its own confirmation`() {
        val hasConfirmation = sut.hasSystemConfirmation

        assertFalse(hasConfirmation)
    }
}
