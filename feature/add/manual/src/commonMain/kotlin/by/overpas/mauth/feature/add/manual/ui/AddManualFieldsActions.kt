package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AddManualFieldsActions(
    val onNameChange: (String) -> Unit,
    val onIssuerChange: (String) -> Unit,
    val onSecretChange: (String) -> Unit,
    val onSecretRevealClick: () -> Unit,
    val onNoteChange: (String) -> Unit,
)
