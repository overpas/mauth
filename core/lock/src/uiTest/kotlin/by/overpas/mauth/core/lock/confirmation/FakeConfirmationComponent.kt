package by.overpas.mauth.core.lock.confirmation

import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeConfirmationComponent(isPromptRequested: Boolean = false) : ConfirmationComponent {

    private val mutableState = MutableStateFlow(
        ConfirmationState(isPromptRequested = isPromptRequested),
    )

    val results = mutableListOf<DeviceAuthResult>()

    override val state: StateFlow<ConfirmationState> =
        mutableState

    override fun onPromptResult(result: DeviceAuthResult) {
        results.add(result)
    }
}
