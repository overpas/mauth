package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.stateInComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

interface OtpComponent {

    val state: StateFlow<OtpState>
}

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultOtpComponent(
    componentContext: ComponentContext,
    otpStoreFactory: OtpStoreFactory,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : OtpComponent, ComponentContext by componentContext {

    private val otpStore = instanceKeeper.getStore {
        otpStoreFactory.create()
    }

    override val state: StateFlow<OtpState> = otpStore.stateFlow
        .map { state -> OtpState(otp = state.otp) }
        .flowOn(computationDispatcher)
        .stateInComponent(OtpState(""))
}
