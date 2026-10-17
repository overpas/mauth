package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.ui.FabMenu
import by.overpas.mauth.core.design.ui.FabMenuItem
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_add_button_label
import by.overpas.mauth.core.strings.accounts_add_menu_close_label
import by.overpas.mauth.core.strings.accounts_add_menu_manual_label
import by.overpas.mauth.core.strings.accounts_add_menu_scan_label
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun AddAccountMenu(
    isOpen: Boolean,
    isExtended: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onScanClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FabMenu(
        label = stringResource(Res.string.accounts_add_button_label),
        closeLabel = stringResource(Res.string.accounts_add_menu_close_label),
        isOpen = isOpen,
        isExtended = isExtended,
        items = listOf(
            FabMenuItem(
                label = stringResource(Res.string.accounts_add_menu_manual_label),
                icon = DesignRes.drawable.ic_key,
                tag = AccountsTags.ADD_MENU_MANUAL_ITEM,
                onSelect = onEnterManuallyClick,
            ),
            FabMenuItem(
                label = stringResource(Res.string.accounts_add_menu_scan_label),
                icon = DesignRes.drawable.ic_qr_code,
                tag = AccountsTags.ADD_MENU_SCAN_ITEM,
                onSelect = onScanClick,
            ),
        ),
        onOpenChange = onOpenChange,
        buttonTag = AccountsTags.ADD_BUTTON,
        scrimTag = AccountsTags.ADD_MENU_SCRIM,
        modifier = modifier,
    )
}
