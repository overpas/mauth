package by.overpas.mauth.feature.export.ui.choose

import androidx.compose.runtime.Stable

@Stable
internal data class ExportChooseActions(
    val onBackClick: () -> Unit,
    val onTickClick: (String) -> Unit,
    val onTickAllClick: () -> Unit,
    val onShowCodesClick: () -> Unit,
)
