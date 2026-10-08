package by.overpas.mauth.core.platform

import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.DataFlavor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class JvmSecureClipboardTest {

    private val clipboard = Clipboard("test")
    private val sut = JvmSecureClipboard { clipboard }

    @Test
    fun `copied text lands on the system clipboard`() {
        val expected = "482913"

        sut.copy("482913")
        val actual = clipboard.getData(DataFlavor.stringFlavor)

        assertEquals(expected, actual)
    }

    @Test
    fun `the app shows its own confirmation`() {
        val hasConfirmation = sut.hasSystemConfirmation

        assertFalse(hasConfirmation)
    }
}
