package by.overpas.mauth.core.lock.prompt

import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationRequest.Biometric
import androidx.biometric.AuthenticationResult
import androidx.biometric.BiometricPrompt
import androidx.biometric.compose.rememberAuthenticationLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun rememberDeviceAuthPrompt(
    onResult: (DeviceAuthResult) -> Unit,
): (title: String) -> Unit {
    val launcher = rememberAuthenticationLauncher { result ->
        onResult(result.toDeviceAuthResult())
    }
    return remember(launcher) {
        { title ->
            launcher.launch(
                AuthenticationRequest.biometricRequest(title, Biometric.Fallback.DeviceCredential) {
                    setMinStrength(Biometric.Strength.Class2)
                },
            )
        }
    }
}

private fun AuthenticationResult.toDeviceAuthResult(): DeviceAuthResult =
    when (this) {
        is AuthenticationResult.Success -> DeviceAuthResult.Confirmed

        is AuthenticationResult.Error -> when (errorCode) {
            BiometricPrompt.ERROR_USER_CANCELED,
            BiometricPrompt.ERROR_NEGATIVE_BUTTON,
            BiometricPrompt.ERROR_CANCELED,
            -> DeviceAuthResult.Cancelled

            else -> DeviceAuthResult.Failed
        }

        is AuthenticationResult.CustomFallbackSelected -> DeviceAuthResult.Failed
    }
