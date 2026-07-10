package by.overpass.mauth.feature.codes

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag

@OptIn(ExperimentalTestApi::class)
class CodesPage(
    private val composeUiTest: ComposeUiTest,
    private val component: CodesComponent,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            CodesUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertDisplayedCodeEquals(value: String) = with(composeUiTest) {
        onNodeWithTag("code")
            .assertIsDisplayed()
            .assertTextEquals(value)
    }
}
