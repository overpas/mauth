package by.overpass.mauth.feature.otp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface OtpComponent {

    val state: StateFlow<OtpState>
}

class DefaultOtpComponent : OtpComponent {

    override val state: StateFlow<OtpState> =
        MutableStateFlow(OtpState("123456"))
}
