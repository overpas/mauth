package by.overpas.mauth.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.RootComponent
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
import com.arkivanov.decompose.extensions.compose.stack.Children

@Composable
fun RootUi(
    component: RootComponent,
    modifier: Modifier = Modifier,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit = { onResult ->
        rememberQrImagePicker(onResult)
    },
) {
    Children(
        stack = component.stack,
        modifier = modifier.testTag(RootTags.CHILDREN),
    ) { createdChild ->
        when (val child = createdChild.instance) {
            is RootComponent.Child.Accounts -> {
                AccountsUi(
                    component = child.component,
                    emptyState = { emptyStateModifier ->
                        AccountsEmptyUi(component = child.add, modifier = emptyStateModifier)
                    },
                    addMenu = { isVisible, isExtended, addMenuModifier ->
                        AccountsAddMenuUi(
                            component = child.add,
                            isVisible = isVisible,
                            isExtended = isExtended,
                            modifier = addMenuModifier,
                        )
                    },
                    status = { statusModifier ->
                        AccountsImageStatusUi(component = child.image, modifier = statusModifier)
                    },
                    sheets = {
                        AccountsImageUi(
                            component = child.image,
                            rememberImagePicker = rememberImagePicker,
                        )
                        AccountsCameraAccessUi(component = child.cameraAccess)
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
                        ImportScannerUi(component = child.scanner, modifier = scannerModifier)
                    },
                    sheets = {
                        ImportCameraAccessUi(component = child.cameraAccess)
                        ImportMissingCodesUi(component = child.scanner)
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
        }
    }
}
