package by.overpas.mauth.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.rememberQrImagePicker
import by.overpas.mauth.feature.accounts.ui.AccountsUi
import by.overpas.mauth.feature.add.importing.ui.ImportUi
import by.overpas.mauth.feature.add.manual.ui.AddManualUi
import by.overpas.mauth.feature.add.scan.ui.ScanUi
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
                    modifier = Modifier.fillMaxSize(),
                    rememberImagePicker = rememberImagePicker,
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
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
