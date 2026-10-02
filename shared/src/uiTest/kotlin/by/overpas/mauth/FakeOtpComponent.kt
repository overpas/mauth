package by.overpas.mauth

import by.overpas.mauth.feature.otp.OtpComponent
import by.overpas.mauth.feature.otp.OtpState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeOtpComponent : OtpComponent {

    override val state: StateFlow<OtpState> = MutableStateFlow(OtpState(emptyList()))

    override fun onLongClick(otpId: String) =
        Unit

    override fun onDeleteClick() =
        Unit

    override fun onDeleteConfirm() =
        Unit

    override fun onDismiss() =
        Unit
}
