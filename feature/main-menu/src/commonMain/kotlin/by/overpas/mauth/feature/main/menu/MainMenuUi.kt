package by.overpas.mauth.feature.main.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.main_menu_add_button_label
import org.jetbrains.compose.resources.stringResource

internal object Tags {

    private const val SCREEN_PREFIX = "main-menu"

    const val ROOT_CONTAINER = "$SCREEN_PREFIX-root-container"

    const val ADD_BUTTON = "$SCREEN_PREFIX-add-button"
}

@Composable
fun MainMenuUi(
    component: MainMenuComponent,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier.testTag(Tags.ROOT_CONTAINER),
    ) {
        content()
        Button(
            onClick = component::onAddClick,
            modifier = Modifier.align(Alignment.BottomEnd)
                .testTag(Tags.ADD_BUTTON),
        ) {
            Text(text = stringResource(Res.string.main_menu_add_button_label))
        }
    }
}
