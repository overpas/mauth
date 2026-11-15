package by.overpas.mauth.feature.export.ui.codes

import androidx.compose.runtime.Stable

@Stable
internal data class ExportCodesActions(
    val onCloseClick: () -> Unit,
    val onPreviousClick: () -> Unit,
    val onNextClick: () -> Unit,
    val onDoneClick: () -> Unit,
)
