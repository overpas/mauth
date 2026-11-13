package by.overpas.mauth.feature.add.importing.ui.missing

import androidx.compose.runtime.Stable

@Stable
internal data class MissingCodesActions(
    val onScanClick: () -> Unit,
    val onReviewClick: () -> Unit,
    val onCancelClick: () -> Unit,
)
