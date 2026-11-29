package by.overpas.mauth.main

import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.importing.ImportScannerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeImportScannerComponent : ImportScannerComponent {

    override val state: StateFlow<ImportScannerState> = MutableStateFlow(ImportScannerState())

    override fun onCodeRead(text: String) =
        Unit

    override fun onTorchClick() =
        Unit

    override fun onTorchAvailabilityChange(isAvailable: Boolean) =
        Unit

    override fun onCameraError() =
        Unit

    override fun onStopScanningClick() =
        Unit

    override fun onScanMissingClick() =
        Unit

    override fun onReviewFoundClick() =
        Unit

    override fun onCancelClick() =
        Unit
}
