package by.overpas.mauth.core.lock.confirmation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.lock.FakeDeviceAuthPrompt

object ConfirmationPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        component: ConfirmationComponent,
        prompt: FakeDeviceAuthPrompt,
    ) {
        setContent {
            ConfirmationUi(
                component = component,
                rememberPrompt = { onResult -> prompt.remember(onResult) },
            )
        }
        waitForIdle()
    }
}
