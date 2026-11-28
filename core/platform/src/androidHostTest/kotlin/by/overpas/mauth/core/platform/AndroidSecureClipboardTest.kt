package by.overpas.mauth.core.platform

import android.content.ClipboardManager
import android.content.Context
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidSecureClipboardTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val clipboardManager = context.getSystemService(ClipboardManager::class.java)
    private val sut = AndroidSecureClipboard(context)

    @Test
    fun copiedTextBecomesThePrimaryClip() {
        val expected = "482913"

        sut.copy("482913")
        val actual = clipboardManager.primaryClip?.getItemAt(0)?.text?.toString()

        assertEquals(expected, actual)
    }

    @Test
    fun copiedClipIsMarkedSensitive() {
        sut.copy("482913")
        val isSensitive = clipboardManager.primaryClip?.description?.extras?.getBoolean(
            EXTRA_IS_SENSITIVE,
        )

        assertEquals(true, isSensitive)
    }

    @Test
    fun systemShowsItsOwnConfirmation() {
        val hasConfirmation = sut.hasSystemConfirmation

        assertTrue(hasConfirmation)
    }
}
