package by.overpas.mauth

import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportNavigator
import by.overpas.mauth.feature.add.importing.ImportState
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeImportComponent(private val navigator: ImportNavigator) : ImportComponent {

    override val state: StateFlow<ImportState> = MutableStateFlow(ImportState())

    override val stack: Value<ChildStack<*, ImportComponent.Child>> =
        MutableValue(
            ChildStack(
                configuration = ImportComponent.Child.Pick,
                instance = ImportComponent.Child.Pick,
            ),
        )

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
