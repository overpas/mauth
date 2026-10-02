package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.otp_delete_dialog_cancel_label
import by.overpas.mauth.core.strings.otp_delete_dialog_confirm_label
import by.overpas.mauth.core.strings.otp_delete_dialog_message
import by.overpas.mauth.core.strings.otp_delete_dialog_title
import by.overpas.mauth.core.strings.otp_menu_delete_label
import by.overpas.mauth.feature.otp.OtpComponent
import by.overpas.mauth.feature.otp.OtpState
import org.jetbrains.compose.resources.stringResource

@Composable
fun OtpUi(
    component: OtpComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    OtpContent(
        state = state,
        onLongClick = component::onLongClick,
        onDeleteClick = component::onDeleteClick,
        onDeleteConfirm = component::onDeleteConfirm,
        onDismiss = component::onDismiss,
        modifier = modifier,
    )
}

@Composable
private fun OtpContent(
    state: OtpState,
    onLongClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.testTag(OtpTags.LIST),
    ) {
        state.otps.forEachIndexed { index, otp ->
            Box {
                Text(
                    text = otp.code,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .testTag(OtpTags.code(index))
                        .combinedClickable(
                            onClick = {},
                            onLongClick = { onLongClick(otp.id) },
                        ),
                )
                DropdownMenu(
                    expanded = state.menuOtpId == otp.id,
                    onDismissRequest = onDismiss,
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(Res.string.otp_menu_delete_label)) },
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag(OtpTags.DELETE_MENU_ITEM),
                    )
                }
            }
        }
    }
    if (state.isDeleteConfirmationShown) {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = onDeleteConfirm,
                    modifier = Modifier.testTag(OtpTags.DELETE_CONFIRM_BUTTON),
                ) {
                    Text(text = stringResource(Res.string.otp_delete_dialog_confirm_label))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(Res.string.otp_delete_dialog_cancel_label))
                }
            },
            title = { Text(text = stringResource(Res.string.otp_delete_dialog_title)) },
            text = { Text(text = stringResource(Res.string.otp_delete_dialog_message)) },
        )
    }
}
