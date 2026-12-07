package by.overpas.mauth.main.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.lock.confirmation.ConfirmationUi
import by.overpas.mauth.core.lock.prompt.RememberDeviceAuthPrompt
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.feature.accounts.ui.AccountsUi
import by.overpas.mauth.feature.accounts.ui.add.AccountsAddMenuUi
import by.overpas.mauth.feature.accounts.ui.add.AccountsEmptyUi
import by.overpas.mauth.feature.accounts.ui.camera.AccountsCameraAccessUi
import by.overpas.mauth.feature.accounts.ui.image.AccountsImageStatusUi
import by.overpas.mauth.feature.accounts.ui.image.AccountsImageUi
import by.overpas.mauth.feature.add.importing.ui.ImportUi
import by.overpas.mauth.feature.add.importing.ui.camera.ImportCameraAccessUi
import by.overpas.mauth.feature.add.importing.ui.missing.ImportMissingCodesUi
import by.overpas.mauth.feature.add.importing.ui.scanner.ImportScannerUi
import by.overpas.mauth.feature.add.manual.ui.AddManualUi
import by.overpas.mauth.feature.add.scan.ui.ScanUi
import by.overpas.mauth.feature.edit.ui.EditAccountUi
import by.overpas.mauth.feature.export.ui.ExportUi
import by.overpas.mauth.feature.lock.ui.settings.AppLockSettingsUi
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncUi
import by.overpas.mauth.main.MainFlowComponent
import com.arkivanov.decompose.extensions.compose.stack.Children

@Composable
internal fun MainFlowUi(
    component: MainFlowComponent,
    rememberPrompt: RememberDeviceAuthPrompt,
    modifier: Modifier = Modifier,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit,
) {
    Children(
        stack = component.stack,
        modifier = modifier.testTag(MainFlowTags.CHILDREN),
    ) { createdChild ->
        when (val child = createdChild.instance) {
            is MainFlowComponent.Child.Accounts -> {
                AccountsChildUi(
                    child = child,
                    rememberPrompt = rememberPrompt,
                    rememberImagePicker = rememberImagePicker,
                )
            }

            is MainFlowComponent.Child.AddManual -> {
                AddManualUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is MainFlowComponent.Child.Scan -> {
                ScanUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is MainFlowComponent.Child.Import -> {
                ImportUi(
                    component = child.component,
                    scanner = { scannerModifier ->
                        ImportScannerUi(
                            component = child.importScannerComponent,
                            modifier = scannerModifier,
                        )
                    },
                    sheets = {
                        ImportCameraAccessUi(component = child.cameraAccessComponent)
                        ImportMissingCodesUi(component = child.importScannerComponent)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is MainFlowComponent.Child.EditAccount -> {
                EditAccountUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is MainFlowComponent.Child.Export -> {
                ExportUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is MainFlowComponent.Child.GoogleDriveSync -> {
                GoogleDriveSyncUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
                ConfirmationUi(
                    component = child.confirmationComponent,
                    rememberPrompt = rememberPrompt,
                )
            }

            is MainFlowComponent.Child.AppLockSettings -> {
                AppLockSettingsUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                    rememberPrompt = rememberPrompt,
                )
            }
        }
    }
}

@Composable
private fun AccountsChildUi(
    child: MainFlowComponent.Child.Accounts,
    rememberPrompt: RememberDeviceAuthPrompt,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit,
) {
    AccountsUi(
        component = child.component,
        emptyState = { emptyStateModifier ->
            AccountsEmptyUi(
                component = child.accountsAddComponent,
                modifier = emptyStateModifier,
            )
        },
        addMenu = { isVisible, isExtended, addMenuModifier ->
            AccountsAddMenuUi(
                component = child.accountsAddComponent,
                isVisible = isVisible,
                isExtended = isExtended,
                modifier = addMenuModifier,
            )
        },
        status = { statusModifier ->
            AccountsImageStatusUi(
                component = child.accountsImageComponent,
                modifier = statusModifier,
            )
        },
        sheets = {
            AccountsImageUi(
                component = child.accountsImageComponent,
                rememberImagePicker = rememberImagePicker,
            )
            AccountsCameraAccessUi(component = child.cameraAccessComponent)
            ConfirmationUi(
                component = child.confirmationComponent,
                rememberPrompt = rememberPrompt,
            )
        },
        modifier = Modifier.fillMaxSize(),
    )
}
