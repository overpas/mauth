package by.overpas.mauth.feature.edit.ui

import androidx.compose.runtime.Stable

@Stable
internal data class EditAccountFieldsActions(
    val onNameChange: (String) -> Unit,
    val onIssuerChange: (String) -> Unit,
    val onNoteChange: (String) -> Unit,
)
