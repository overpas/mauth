package by.overpas.mauth.main

import by.overpas.mauth.feature.add.scan.ScanComponent
import by.overpas.mauth.feature.add.scan.ScanNavigator
import by.overpas.mauth.feature.add.scan.ScanState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeScanComponent(private val navigator: ScanNavigator) : ScanComponent {

    override val state: StateFlow<ScanState> = MutableStateFlow(ScanState())

    override fun onCodeRead(text: String) =
        Unit

    override fun onTorchClick() =
        Unit

    override fun onTorchAvailabilityChange(isAvailable: Boolean) =
        Unit

    override fun onCameraError() =
        Unit

    override fun onEnterManuallyClick() {
        navigator.navigateToAddManually()
    }

    override fun onCloseClick() {
        navigator.close()
    }
}
