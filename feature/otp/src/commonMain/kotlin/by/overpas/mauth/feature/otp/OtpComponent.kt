package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.stateInComponent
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

interface OtpComponent {

    val state: StateFlow<OtpState>

    interface Factory {

        fun create(componentContext: ComponentContext): OtpComponent
    }
}

@AssistedInject
@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultOtpComponent(
    @Assisted componentContext: ComponentContext,
    otpStoreFactory: OtpStoreFactory,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : OtpComponent,
    ComponentContext by componentContext {

    @AssistedFactory
    internal abstract class Factory : OtpComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultOtpComponent
    }

    private val otpStore = instanceKeeper.getStore {
        otpStoreFactory.create(autoInit = true)
    }

    override val state: StateFlow<OtpState> = otpStore.stateFlow
        .map { state -> OtpState(otp = state.otp) }
        .flowOn(computationDispatcher)
        .stateInComponent(OtpState(""))
}

class PreviewOtpComponent : OtpComponent {

    override val state: StateFlow<OtpState> = MutableStateFlow(OtpState("123456"))
}
