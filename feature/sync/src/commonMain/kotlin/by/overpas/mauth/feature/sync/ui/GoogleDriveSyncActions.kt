package by.overpas.mauth.feature.sync.ui

import androidx.compose.runtime.Stable
import by.overpas.mauth.feature.sync.ui.delete.DeleteActions
import by.overpas.mauth.feature.sync.ui.turnoff.TurnOffActions

@Stable
internal data class GoogleDriveSyncActions(
    val onBackClick: () -> Unit,
    val onSwitchClick: () -> Unit,
    val onSignInAgainClick: () -> Unit,
    val turnOff: TurnOffActions,
    val delete: DeleteActions,
)
