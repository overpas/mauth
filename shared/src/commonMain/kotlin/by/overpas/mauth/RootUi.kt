package by.overpas.mauth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpass.mauth.feature.codes.CodesUi
import by.overpass.mauth.feature.main.menu.MainMenuUi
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
                    modifier = Modifier.fillMaxSize(),
                ) {
                    CodesUi(
                        component = child.codesComponent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
