package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.feature.add.manual.ui.AddManualUi
import by.overpas.mauth.feature.otp.OtpUi
import by.overpas.mauth.feature.main.menu.MainMenuUi
import com.arkivanov.decompose.extensions.compose.stack.Children

@Composable
fun RootUi(component: RootComponent, modifier: Modifier = Modifier) {
    Children(
        stack = component.stack,
        modifier = modifier.testTag("root_children"),
    ) { createdChild ->
        when (val child = createdChild.instance) {
            is RootComponent.Child.MainMenu -> {
                MainMenuUi(
                    component = child.mainMenuComponent,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    OtpUi(
                        component = child.otpComponent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            is RootComponent.Child.AddManual -> {
                AddManualUi(
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
