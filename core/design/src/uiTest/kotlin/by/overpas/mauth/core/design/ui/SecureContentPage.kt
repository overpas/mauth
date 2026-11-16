package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed

private const val CONTENT_TEXT = "Secret content"
private const val COVER_TEXT = "Cover"

object SecureContentPage {

    private val content = hasText(CONTENT_TEXT)
    private val cover = hasText(COVER_TEXT)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(lifecycleOwner: LifecycleOwner) {
        setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
                FlatbirdTheme {
                    SecureContent(
                        cover = { FlatbirdText(text = COVER_TEXT) },
                        content = { FlatbirdText(text = CONTENT_TEXT) },
                    )
                }
            }
        }
    }

    fun assertContentIsDisplayed() {
        content.assertIsDisplayed()
    }

    fun assertContentDoesNotExist() {
        content.assertDoesNotExist()
    }

    fun assertCoverIsDisplayed() {
        cover.assertIsDisplayed()
    }

    fun assertCoverDoesNotExist() {
        cover.assertDoesNotExist()
    }
}
