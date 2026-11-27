package by.overpas.mauth

import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.confirmation.ConfirmationComponent
import by.overpas.mauth.core.lock.confirmation.ConfirmationState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeConfirmationComponent : ConfirmationComponent {

    override val state: StateFlow<ConfirmationState> = MutableStateFlow(ConfirmationState())

    override fun onResult(result: DeviceAuthResult) =
        Unit
}
