package by.overpas.mauth

import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.export.ExportNavigator
import by.overpas.mauth.feature.export.ExportState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeExportComponent(private val navigator: ExportNavigator) : ExportComponent {

    override val state: StateFlow<ExportState> = MutableStateFlow(ExportState())

    override fun onCloseClick() {
        navigator.close()
    }

    override fun onTransferCodesClick() =
        Unit

    override fun onSingleCodesClick() =
        Unit

    override fun onBackClick() =
        Unit

    override fun onTickClick(id: String) =
        Unit

    override fun onTickAllClick() =
        Unit

    override fun onShowCodesClick() =
        Unit

    override fun onConfirmClick() =
        Unit

    override fun onCancelClick() =
        Unit

    override fun onPreviousClick() =
        Unit

    override fun onNextClick() =
        Unit

    override fun onDoneClick() =
        Unit
}
