package by.overpas.mauth.feature.export.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.theme.FlatbirdTheme

object ExportPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(screen: ExportScreen) {
        setContent {
            FlatbirdTheme {
                ExportUi(
                    component = screen.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        waitForIdle()
    }
}
