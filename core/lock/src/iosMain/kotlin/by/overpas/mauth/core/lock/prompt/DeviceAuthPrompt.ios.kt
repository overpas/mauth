package by.overpas.mauth.core.lock.prompt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAErrorAppCancel
import platform.LocalAuthentication.LAErrorSystemCancel
import platform.LocalAuthentication.LAErrorUserCancel
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private val CANCEL_CODES = setOf(LAErrorUserCancel, LAErrorSystemCancel, LAErrorAppCancel)

@Composable
internal actual fun rememberDeviceAuthPrompt(
    onResult: (DeviceAuthResult) -> Unit,
): (title: String) -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    return { title ->
        LAContext().evaluatePolicy(
            policy = LAPolicyDeviceOwnerAuthentication,
            localizedReason = title,
        ) { isSuccess, error ->
            val result = when {
                isSuccess -> DeviceAuthResult.Confirmed
                error?.code in CANCEL_CODES -> DeviceAuthResult.Cancelled
                else -> DeviceAuthResult.Failed
            }
            dispatch_async(dispatch_get_main_queue()) { currentOnResult(result) }
        }
    }
}
