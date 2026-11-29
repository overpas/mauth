package by.overpas.mauth.main

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

internal class FakeAddManualComponent : AddManualComponent {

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

    override fun onCounterChanged(counter: Long) =
        Unit

    override fun onDigitsChanged(digits: Int) =
        Unit

    override fun onSecretRevealClick() =
        Unit

    override fun onSaveClick() =
        Unit

    override fun onBackClick() =
        Unit
}
