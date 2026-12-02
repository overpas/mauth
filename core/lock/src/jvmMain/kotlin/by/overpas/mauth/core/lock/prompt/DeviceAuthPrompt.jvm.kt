package by.overpas.mauth.core.lock.prompt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
internal actual fun rememberDeviceAuthPrompt(
    onResult: (DeviceAuthResult) -> Unit,
): (title: String) -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    return { currentOnResult(DeviceAuthResult.Failed) }
}
