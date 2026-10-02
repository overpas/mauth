package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

interface OtpComponent {

    val state: StateFlow<OtpState>

    fun onLongClick(otpId: String)

    fun onDeleteClick()

    fun onDeleteConfirm()

    fun onDismiss()

    interface Factory {

        fun create(componentContext: ComponentContext): OtpComponent
    }
}

@AssistedInject
@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultOtpComponent(
    @Assisted componentContext: ComponentContext,
    otpStoreFactory: OtpStoreFactory,
    deleteOtpStoreFactory: DeleteOtpStoreFactory,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : OtpComponent,
    ComponentContext by componentContext {

    private val otpStore = instanceKeeper.getStore {
        otpStoreFactory.create(autoInit = true)
    }

    private val deleteOtpStore = instanceKeeper.getStore {
        deleteOtpStoreFactory.create()
    }

    override val state: StateFlow<OtpState> =
        combine(otpStore.stateFlow, deleteOtpStore.stateFlow) { otpState, deleteOtpState ->
            OtpState(
                otps = otpState.otps,
                menuOtpId = when (deleteOtpState) {
                    is DeleteOtpStore.State.Menu -> deleteOtpState.otpId
                    DeleteOtpStore.State.Idle, is DeleteOtpStore.State.Confirmation -> null
                },
                isDeleteConfirmationShown = deleteOtpState is DeleteOtpStore.State.Confirmation,
            )
        }
            .flowOn(computationDispatcher)
            .stateIn(instanceScope, componentSharing, OtpState(emptyList()))

    override fun onLongClick(otpId: String) {
        deleteOtpStore.accept(DeleteOtpStore.Intent.OnLongClick(otpId))
    }

    override fun onDeleteClick() {
        deleteOtpStore.accept(DeleteOtpStore.Intent.OnDeleteClick)
    }

    override fun onDeleteConfirm() {
        deleteOtpStore.accept(DeleteOtpStore.Intent.OnDeleteConfirm)
    }

    override fun onDismiss() {
        deleteOtpStore.accept(DeleteOtpStore.Intent.OnDismiss)
    }

    @AssistedFactory
    internal abstract class Factory : OtpComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultOtpComponent
    }
}

class PreviewOtpComponent : OtpComponent {

    override val state: StateFlow<OtpState> = MutableStateFlow(
        OtpState(
            listOf(
                OtpItem(id = "1", code = "123456"),
                OtpItem(id = "2", code = "654321"),
            ),
        ),
    )

    override fun onLongClick(otpId: String) =
        Unit

    override fun onDeleteClick() =
        Unit

    override fun onDeleteConfirm() =
        Unit

    override fun onDismiss() =
        Unit
}
