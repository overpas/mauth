package by.overpas.mauth.feature.main.menu.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.main_menu_add_button_label
import by.overpas.mauth.feature.main.menu.MainMenuComponent
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainMenuUi(
    component: MainMenuComponent,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier.testTag(MainMenuTags.ROOT_CONTAINER),
    ) {
        content()
        Button(
            onClick = component::onAddClick,
            modifier = Modifier.align(Alignment.BottomEnd)
                .testTag(MainMenuTags.ADD_BUTTON),
        ) {
            Text(text = stringResource(Res.string.main_menu_add_button_label))
        }
    }
}
