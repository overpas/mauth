package by.overpas.mauth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.lock.prompt.DefaultRememberDeviceAuthPrompt
import by.overpas.mauth.core.lock.prompt.RememberDeviceAuthPrompt
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.rememberQrImagePicker
import by.overpas.mauth.feature.lock.ui.unlock.LockScreenUi
import by.overpas.mauth.main.ui.MainFlowUi
import com.arkivanov.decompose.extensions.compose.subscribeAsState

@Composable
fun RootUi(
    component: RootComponent,
    modifier: Modifier = Modifier,
    rememberPrompt: RememberDeviceAuthPrompt = DefaultRememberDeviceAuthPrompt,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit = { onResult ->
        rememberQrImagePicker(onResult)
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
        MainFlowUi(
            component = component.main,
            rememberPrompt = rememberPrompt,
            rememberImagePicker = rememberImagePicker,
            modifier = modifier,
        )
    }
}
