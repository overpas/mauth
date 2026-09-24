package by.overpas.mauth.feature.otp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreviewOtpComponent : OtpComponent {

    override val state: StateFlow<OtpState> = MutableStateFlow(OtpState("123456"))
}
