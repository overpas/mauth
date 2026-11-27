package by.overpas.mauth.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.confirmation.ConfirmationUi
import by.overpas.mauth.core.lock.rememberDeviceAuthPrompt
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.rememberQrImagePicker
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
import by.overpas.mauth.feature.export.ui.ExportUi
import by.overpas.mauth.feature.lock.ui.settings.AppLockSettingsUi
import by.overpas.mauth.feature.lock.ui.unlock.LockScreenUi
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncUi
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

@Composable
fun RootUi(
    component: RootComponent,
    modifier: Modifier = Modifier,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit = { onResult ->
        rememberQrImagePicker(onResult)
    },
    rememberPrompt: @Composable (
        onResult: (DeviceAuthResult) -> Unit,
    ) -> (title: String) -> Unit = { onResult ->
        rememberDeviceAuthPrompt(onResult)
    },
) {
    val lockSlot by component.lock.subscribeAsState()
    val lockChild = lockSlot.child?.instance
    if (lockChild != null) {
        LockScreenUi(
            component = lockChild.component,
            modifier = modifier,
            rememberPrompt = rememberPrompt,
        )
    } else {
        RootChildren(
            stack = component.stack,
            rememberImagePicker = rememberImagePicker,
            rememberPrompt = rememberPrompt,
            modifier = modifier,
        )
    }
}

@Composable
private fun RootChildren(
    stack: Value<ChildStack<*, RootComponent.Child>>,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit,
    rememberPrompt: @Composable (
        onResult: (DeviceAuthResult) -> Unit,
    ) -> (title: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = stack,
        modifier = modifier.testTag(RootTags.CHILDREN),
    ) { createdChild ->
        when (val child = createdChild.instance) {
            is RootComponent.Child.Accounts -> {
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

            is RootComponent.Child.AddManual -> {
                AddManualUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is RootComponent.Child.Scan -> {
                ScanUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is RootComponent.Child.Import -> {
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

            is RootComponent.Child.Export -> {
                ExportUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is RootComponent.Child.GoogleDriveSync -> {
                GoogleDriveSyncUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                )
                ConfirmationUi(
                    component = child.confirmationComponent,
                    rememberPrompt = rememberPrompt,
                )
            }

            is RootComponent.Child.AppLock -> {
                AppLockSettingsUi(
                    component = child.component,
                    modifier = Modifier.fillMaxSize(),
                    rememberPrompt = rememberPrompt,
                )
            }
        }
    }
}
