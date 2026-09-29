package by.overpas.notes.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.notes.RootComponent

object RootPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: RootComponent) {
        setContent {
            RootUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
