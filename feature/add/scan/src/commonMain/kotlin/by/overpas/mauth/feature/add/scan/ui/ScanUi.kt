package by.overpas.mauth.feature.add.scan.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.QrCameraPreview
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.ScannerViewfinder
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.scan_hint
import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.add.scan.ScanState
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScanUi(
    component: ScanComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        ScanActions(
            onCodeRead = component::onCodeRead,
            onTorchClick = component::onTorchClick,
            onTorchAvailabilityChange = component::onTorchAvailabilityChange,
            onCameraError = component::onCameraError,
            onEnterManuallyClick = component::onEnterManuallyClick,
            onCloseClick = component::onCloseClick,
        )
    }
    FlatbirdTheme(darkTheme = true) {
        ScanContent(
            state = state,
            actions = actions,
            modifier = modifier,
        )
    }
}

@Composable
private fun ScanContent(
    state: ScanState,
    actions: ScanActions,
    modifier: Modifier = Modifier,
) {
    ScannerViewfinder(
        hint = stringResource(Res.string.scan_hint),
        hintTag = ScanTags.HINT,
        feed = {
            QrCameraPreview(
                isTorchOn = state.isTorchOn,
                onCodeRead = actions.onCodeRead,
                onTorchAvailabilityChange = actions.onTorchAvailabilityChange,
                onCameraError = actions.onCameraError,
                modifier = Modifier.fillMaxSize(),
            )
        },
        modifier = modifier.testTag(ScanTags.ROOT_CONTAINER),
        topBar = {
            ScanTopBar(
                isTorchAvailable = state.isTorchAvailable,
                isTorchOn = state.isTorchOn,
                onCloseClick = actions.onCloseClick,
                onTorchClick = actions.onTorchClick,
            )
        },
        banner = {
            state.notice?.let { notice -> ScanNoticeBanner(notice = notice) }
        },
        bottomBar = {
            ScanBottomBar(onEnterManuallyClick = actions.onEnterManuallyClick)
        },
    )
}
