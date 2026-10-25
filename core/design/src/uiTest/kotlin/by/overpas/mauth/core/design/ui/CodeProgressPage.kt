package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertIsDisplayed

private const val MARK_TAG = "code-progress-mark"

object CodeProgressPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        marks: List<Boolean>,
        description: String,
    ) {
        setContent {
            FlatbirdTheme {
                CodeProgress(
                    marks = marks,
                    description = description,
                    markTag = { index -> "${MARK_TAG}-$index" },
                )
            }
        }
    }

    fun assertDescriptionIsDisplayed(description: String) {
        hasContentDescription(description).assertIsDisplayed()
    }

    fun assertMarkIsDisplayed(index: Int) {
        hasTestTag("${MARK_TAG}-$index").assertIsDisplayed()
    }
}
