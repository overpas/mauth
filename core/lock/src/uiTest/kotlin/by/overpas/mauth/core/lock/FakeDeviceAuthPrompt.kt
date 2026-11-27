package by.overpas.mauth.core.lock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult

class FakeDeviceAuthPrompt(private val result: DeviceAuthResult? = null) {

    val titles = mutableListOf<String>()

    @Composable
    fun remember(onResult: (DeviceAuthResult) -> Unit): (title: String) -> Unit {
        val currentOnResult by rememberUpdatedState(onResult)
        return { title ->
            titles.add(title)
            result?.let(currentOnResult)
        }
    }
}
