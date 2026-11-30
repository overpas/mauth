package by.overpas.mauth.core.lock.confirmation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.lock.prompt.DefaultRememberDeviceAuthPrompt
import by.overpas.mauth.core.lock.prompt.DeviceAuthPromptEffect
import by.overpas.mauth.core.lock.prompt.RememberDeviceAuthPrompt
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_prompt_confirm_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConfirmationUi(
    component: ConfirmationComponent,
    rememberPrompt: RememberDeviceAuthPrompt = DefaultRememberDeviceAuthPrompt,
) {
    val state by component.state.collectAsStateWithLifecycle()
    DeviceAuthPromptEffect(
        isRequested = state.isPromptRequested,
        title = stringResource(Res.string.lock_prompt_confirm_title),
        onResult = component::onPromptResult,
        rememberPrompt = rememberPrompt,
    )
}
