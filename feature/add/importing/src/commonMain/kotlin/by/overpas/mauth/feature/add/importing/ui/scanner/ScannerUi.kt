package by.overpas.mauth.feature.add.importing.ui.scanner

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
import by.overpas.mauth.core.strings.import_scanner_hint
import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.importing.ImportScannerState
import by.overpas.mauth.feature.add.importing.ui.ImportNoticeBanner
import by.overpas.mauth.feature.add.importing.ui.ImportTags
import org.jetbrains.compose.resources.stringResource

@Composable
fun ImportScannerUi(
    component: ImportScannerComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        ImportScannerActions(
            onCodeRead = component::onCodeRead,
            onTorchClick = component::onTorchClick,
            onTorchAvailabilityChange = component::onTorchAvailabilityChange,
            onCameraError = component::onCameraError,
            onCloseClick = component::onStopScanningClick,
        )
    }
    ImportScannerContent(
        state = state,
        actions = actions,
        modifier = modifier,
    )
}

@Composable
internal fun ImportScannerContent(
    state: ImportScannerState,
    actions: ImportScannerActions,
    modifier: Modifier = Modifier,
) {
    FlatbirdTheme(darkTheme = true) {
        ScannerViewfinder(
            hint = stringResource(Res.string.import_scanner_hint),
            hintTag = ImportTags.SCANNER_HINT,
            feed = {
                QrCameraPreview(
                    isTorchOn = state.isTorchOn,
                    onCodeRead = actions.onCodeRead,
                    onTorchAvailabilityChange = actions.onTorchAvailabilityChange,
                    onCameraError = actions.onCameraError,
                    modifier = Modifier.fillMaxSize(),
                )
            },
            modifier = modifier.testTag(ImportTags.SCANNER_ROOT_CONTAINER),
            topBar = {
                ScannerTopBar(
                    isTorchAvailable = state.isTorchAvailable,
                    isTorchOn = state.isTorchOn,
                    onCloseClick = actions.onCloseClick,
                    onTorchClick = actions.onTorchClick,
                )
            },
            banner = {
                state.notice?.let { notice -> ImportNoticeBanner(notice = notice) }
            },
            bottomBar = {
                if (state.readMarks.any { isRead -> isRead }) {
                    ScannerProgressPanel(state = state, onStopClick = actions.onCloseClick)
                }
            },
        )
    }
}
