package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlin.time.Duration

interface AddManualFieldEditing {

    fun onNameChanged(name: String)

    fun onIssuerChanged(issuer: String)

    fun onSecretChanged(secret: String)

    fun onNoteChanged(note: String)

    fun onSelectType(type: OtpType)

    fun onSelectHashingAlgorithm(hashingAlgorithm: HashingAlgorithm)

    fun onPeriodChanged(period: Duration)

    fun onCounterChanged(counter: Long?)

    fun onDigitsChanged(digits: Int)
}
