package by.overpas.mauth.core.lock

import androidx.compose.runtime.Composable

@Composable
expect fun rememberDeviceAuthPrompt(onResult: (DeviceAuthResult) -> Unit): (title: String) -> Unit
