package by.overpas.mauth.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.lock.prompt.RememberDeviceAuthPrompt

object RootPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        component: RootComponent,
        rememberPrompt: RememberDeviceAuthPrompt = { { } },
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
}
