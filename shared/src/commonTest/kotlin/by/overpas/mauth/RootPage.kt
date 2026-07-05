package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag

@OptIn(ExperimentalTestApi::class)
class RootPage(
    private val composeUiTest: ComposeUiTest,
    private val component: RootComponent,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            RootUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertChildrenDisplayed() = with(composeUiTest) {
        onNodeWithTag("root_children")
            .assertIsDisplayed()
    }
}
