package by.overpas.mauth.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.RootComponent
import com.atiurin.ultron.extensions.assertIsDisplayed

object RootPage {

    private val children = hasTestTag(RootTags.CHILDREN)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: RootComponent) {
        setContent {
            RootUi(
                component = component,
                rememberImagePicker = { {} },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertChildrenDisplayed() {
        children.assertIsDisplayed()
    }
}
