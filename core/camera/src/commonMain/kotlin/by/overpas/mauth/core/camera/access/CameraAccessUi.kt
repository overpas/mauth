package by.overpas.mauth.core.camera.access

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.rememberCameraAccessRequest

@Composable
fun CameraAccessUi(
    component: CameraAccessComponent,
    tags: CameraAccessSheetTags,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val requestCameraAccess = rememberCameraAccessRequest(onResult = component::onResult)
    LaunchedEffect(state.isAccessRequested) {
        if (state.isAccessRequested) {
            requestCameraAccess()
        }
    }
    CameraAccessSheets(
        step = state.step,
        tags = tags,
        onDismiss = component::onStepDismiss,
        onUseCameraClick = component::onUseCameraClick,
        onEnterManuallyClick = component::onEnterManuallyClick,
        onOpenSettingsClick = component::onOpenSettingsClick,
        modifier = modifier,
    )
}
