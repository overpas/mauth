package by.overpas.mauth

import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.feature.accounts.image.AccountsImageComponent
import by.overpas.mauth.feature.accounts.image.AccountsImageState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAccountsImageComponent : AccountsImageComponent {

    override val state: StateFlow<AccountsImageState> = MutableStateFlow(AccountsImageState())

    override fun onLaunch() =
        Unit

    override fun onPicked(image: PickedImage?) =
        Unit

    override fun onProblemDismiss() =
        Unit

    override fun onChooseAnotherClick() =
        Unit
}
