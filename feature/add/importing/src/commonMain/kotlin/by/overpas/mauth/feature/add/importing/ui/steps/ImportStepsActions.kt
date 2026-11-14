package by.overpas.mauth.feature.add.importing.ui.steps

import androidx.compose.runtime.Stable

@Stable
internal data class ImportStepsActions(
    val onBackClick: () -> Unit,
    val onScanClick: () -> Unit,
)
