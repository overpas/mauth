package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.ui.FlatbirdQrCodePage.setContent
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FlatbirdQrCodeTest : ComposeUiTestBase() {

    @Test
    fun codeIsDisplayedWithItsDescription() =
        runUltronUiTest {
            setContent(text = "otpauth-migration://offline?data=CgQKAhI")

            FlatbirdQrCodePage.assertCodeIsDisplayed()
        }

    @Test
    fun codeHasASize() =
        runUltronUiTest {
            setContent(text = "otpauth-migration://offline?data=CgQKAhI")

            val width = FlatbirdQrCodePage.codeWidth()

            assertTrue(width > 0)
        }

    @Test
    fun codeIsSquare() =
        runUltronUiTest {
            setContent(text = "otpauth-migration://offline?data=CgQKAhI")

            val height = FlatbirdQrCodePage.codeHeight()

            assertEquals(FlatbirdQrCodePage.codeWidth(), height)
        }
}
