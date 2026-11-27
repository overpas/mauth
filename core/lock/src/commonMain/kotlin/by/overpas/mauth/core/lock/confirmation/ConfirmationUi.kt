package by.overpas.mauth.core.lock.confirmation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.rememberDeviceAuthPrompt
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_prompt_confirm_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConfirmationUi(
    component: ConfirmationComponent,
    rememberPrompt: @Composable (
        onResult: (DeviceAuthResult) -> Unit,
    ) -> (title: String) -> Unit = { onResult ->
        rememberDeviceAuthPrompt(onResult)
    },
) {
    val state by component.state.collectAsStateWithLifecycle()
    val title = stringResource(Res.string.lock_prompt_confirm_title)
    val showPrompt = rememberPrompt(component::onResult)
    val isPromptRequested = state.isPromptRequested
    LaunchedEffect(isPromptRequested) {
        if (isPromptRequested) {
            showPrompt(title)
        }
    }
}
