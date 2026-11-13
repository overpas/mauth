package by.overpas.mauth.feature.add.importing.ui.review

import androidx.compose.runtime.Stable

@Stable
internal data class ImportReviewActions(
    val onBackClick: () -> Unit,
    val onTickClick: (Int) -> Unit,
    val onTickAllClick: () -> Unit,
    val onImportClick: () -> Unit,
)
