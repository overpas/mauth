package by.overpas.mauth.core.lock.prompt

import androidx.compose.runtime.Composable

@Composable
internal expect fun rememberDeviceAuthPrompt(
    onResult: (DeviceAuthResult) -> Unit,
): (title: String) -> Unit
