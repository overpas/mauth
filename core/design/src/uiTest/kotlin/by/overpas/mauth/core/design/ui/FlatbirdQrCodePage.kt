package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.getNode

private const val DESCRIPTION = "Transfer code"

object FlatbirdQrCodePage {

    private val code = hasContentDescription(DESCRIPTION)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(text: String) {
        setContent {
            FlatbirdTheme {
                FlatbirdQrCode(text = text, contentDescription = DESCRIPTION)
            }
        }
    }

    fun assertCodeIsDisplayed() {
        code.assertIsDisplayed()
    }

    fun codeWidth(): Int =
        code.getNode().size.width

    fun codeHeight(): Int =
        code.getNode().size.height
}
