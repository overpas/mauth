package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import by.overpas.mauth.core.ui.test.node

@OptIn(ExperimentalTestApi::class)
class RootPage(
    private val composeUiTest: ComposeUiTest,
    private val component: RootComponent,
) {

    private val children = node(Tags.CHILDREN)

    fun setContent() = with(composeUiTest) {
        setContent {
            RootUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertChildrenDisplayed() = with(composeUiTest) {
        children()
            .assertIsDisplayed()
    }
}
