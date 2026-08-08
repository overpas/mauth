package by.overpas.mauth.feature.main.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
fun MainMenuUi(
    component: MainMenuComponent,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier.testTag("main-menu-root-container"),
    ) {
        content()
        Button(
            onClick = component::onAddClick,
            modifier = Modifier.align(Alignment.BottomEnd)
                .testTag("main-menu-add-button"),
        ) {
            Text("Add")
        }
    }
}
