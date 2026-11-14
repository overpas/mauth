package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.runtime.Stable
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import kotlin.time.Duration

@Stable
internal data class AdditionalPropertiesActions(
    val onToggle: () -> Unit,
    val onSelectType: (OtpType) -> Unit,
    val onSelectHashingAlgorithm: (HashingAlgorithm) -> Unit,
    val onPeriodChange: (Duration) -> Unit,
    val onCounterChange: (Long) -> Unit,
    val onDigitsChange: (Int) -> Unit,
)
