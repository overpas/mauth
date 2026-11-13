package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AddManualActions(
    val onBackClick: () -> Unit,
    val onSaveClick: () -> Unit,
    val fields: AddManualFieldsActions,
    val additionalProperties: AdditionalPropertiesActions,
)
