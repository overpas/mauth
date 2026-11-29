package by.overpas.mauth.main.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.lock.prompt.RememberDeviceAuthPrompt
import by.overpas.mauth.main.MainFlowComponent
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed

object MainFlowPage {

    private val children = hasTestTag(MainFlowTags.CHILDREN)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        component: MainFlowComponent,
        rememberPrompt: RememberDeviceAuthPrompt = { { } },
    ) {
        setContent {
            MainFlowUi(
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
