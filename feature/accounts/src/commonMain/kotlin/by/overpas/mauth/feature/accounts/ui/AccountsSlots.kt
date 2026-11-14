package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

@Stable
internal data class AccountsSlots(
    val emptyState: @Composable (modifier: Modifier) -> Unit,
    val addMenu: @Composable (isVisible: Boolean, isExtended: Boolean, modifier: Modifier) -> Unit,
    val status: @Composable (modifier: Modifier) -> Unit,
    val sheets: @Composable () -> Unit,
)
