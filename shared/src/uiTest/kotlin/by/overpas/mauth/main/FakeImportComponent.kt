package by.overpas.mauth.main

import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportNavigator
import by.overpas.mauth.feature.add.importing.ImportState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeImportComponent(private val navigator: ImportNavigator) : ImportComponent {

    override val state: StateFlow<ImportState> = MutableStateFlow(ImportState())

    override fun onCloseClick() {
        navigator.close()
    }

    override fun onBackClick() =
        Unit

    override fun onGoogleClick() =
        Unit

    override fun onScanQrClick() {
        navigator.navigateToScan()
    }

    override fun onEnterManuallyClick() {
        navigator.navigateToAddManually()
    }

    override fun onScanTransferCodesClick() =
        Unit

    override fun onTickClick(key: Int) =
        Unit

    override fun onTickAllClick() =
        Unit

    override fun onConfirmClick() {
        navigator.onImported(0)
    }
}
