package by.overpas.mauth.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.lock.DeviceAuthResult
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed

object RootPage {

    private val children = hasTestTag(RootTags.CHILDREN)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        component: RootComponent,
        rememberPrompt: @Composable (
            onResult: (DeviceAuthResult) -> Unit,
        ) -> (title: String) -> Unit = { { } },
    ) {
        setContent {
            RootUi(
                component = component,
                rememberImagePicker = { {} },
                rememberPrompt = rememberPrompt,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertChildrenDisplayed() {
        children.assertIsDisplayed()
    }

    fun assertChildrenDoNotExist() {
        children.assertDoesNotExist()
    }
}
