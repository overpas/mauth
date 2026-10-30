package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.qrimage.PickedImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeAccountsComponent(initialState: AccountsState) : AccountsComponent {

    private val mutableState = MutableStateFlow(initialState)

    override val state: StateFlow<AccountsState> = mutableState

    var chooseImageClickCount: Int = 0
        private set

    var chooseAnotherImageClickCount: Int = 0
        private set

    var imageProblemDismissCount: Int = 0
        private set

    override fun onAccountClick(accountId: String) =
        Unit

    override fun onAccountLongClick(accountId: String) =
        Unit

    override fun onDismiss() =
        Unit

    override fun onNextCodeClick() =
        Unit

    override fun onEditClick() =
        Unit

    override fun onRemoveClick() =
        Unit

    override fun onRemoveConfirm() =
        Unit

    override fun onRemoveCancel() =
        Unit

    override fun onNewAccountClick() =
        Unit

    override fun onNewAccountMenuDismiss() =
        Unit

    override fun onScanClick() =
        Unit

    override fun onEnterManuallyClick() =
        Unit

    override fun onImportClick() =
        Unit

    override fun onChooseImageClick() {
        chooseImageClickCount++
    }

    override fun onImagePicked(image: PickedImage?) =
        Unit

    override fun onImageProblemDismiss() {
        imageProblemDismissCount++
    }

    override fun onChooseAnotherImageClick() {
        chooseAnotherImageClickCount++
    }

    override fun onCameraAccessStepDismiss() =
        Unit

    override fun onUseCameraClick() =
        Unit

    override fun onCameraAccessResult(isGranted: Boolean) =
        Unit

    override fun onOpenSettingsClick() =
        Unit

    override fun onCameraOffManualClick() =
        Unit

    override fun onQueryChange(query: String) =
        Unit

    override fun onClear() =
        Unit

    override fun onAccountAdded(accountId: String) =
        Unit

    override fun onImported(count: Int) =
        Unit
}
