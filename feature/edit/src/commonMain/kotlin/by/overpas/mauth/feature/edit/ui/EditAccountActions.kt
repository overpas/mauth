package by.overpas.mauth.feature.edit.ui

import androidx.compose.runtime.Stable

@Stable
internal data class EditAccountActions(
    val onBackClick: () -> Unit,
    val onSaveClick: () -> Unit,
    val fields: EditAccountFieldsActions,
)
