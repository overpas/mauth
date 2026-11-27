package by.overpas.mauth.core.lock.prompt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

typealias RememberDeviceAuthPrompt = @Composable (
    onResult: (DeviceAuthResult) -> Unit,
) -> (title: String) -> Unit

val DefaultRememberDeviceAuthPrompt: RememberDeviceAuthPrompt = { onResult ->
    rememberDeviceAuthPrompt(onResult)
}

@Composable
fun DeviceAuthPromptEffect(
    isRequested: Boolean,
    title: String,
    onResult: (DeviceAuthResult) -> Unit,
    rememberPrompt: RememberDeviceAuthPrompt = DefaultRememberDeviceAuthPrompt,
) {
    val showPrompt = rememberPrompt(onResult)
    var isShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isRequested) {
        if (!isRequested) {
            isShown = false
        } else if (!isShown) {
            isShown = true
            showPrompt(title)
        }
    }
}
