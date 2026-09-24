package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

class PreviewAddManualComponent : AddManualComponent {

    override val state: StateFlow<AddManualState> = MutableStateFlow(AddManualState())

    override fun onNameChanged(name: String) =
        Unit

    override fun onIssuerChanged(issuer: String) =
        Unit

    override fun onSecretChanged(secret: String) =
        Unit

    override fun onNoteChanged(note: String) =
        Unit

    override fun onAdditionalPropertiesClick() =
        Unit

    override fun onSelectType(type: OtpType) =
        Unit

    override fun onSelectHashingAlgorithm(hashingAlgorithm: HashingAlgorithm) =
        Unit

    override fun onPeriodChanged(period: Duration) =
        Unit

    override fun onCounterChanged(counter: Long?) =
        Unit

    override fun onDigitsChanged(digits: Int) =
        Unit

    override fun onSaveClick() =
        Unit
}
