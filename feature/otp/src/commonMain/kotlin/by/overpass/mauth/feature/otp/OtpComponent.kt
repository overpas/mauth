package by.overpass.mauth.feature.otp

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface OtpComponent {

    val state: StateFlow<OtpState>
}

internal class DefaultOtpComponent(
    componentContext: ComponentContext,
    otpStoreFactory: OtpStore.Factory,
) : OtpComponent, ComponentContext by componentContext {

    private val otpStore = instanceKeeper.getStore {
        otpStoreFactory.create()
    }

    override val state: StateFlow<OtpState> = // TODO
        MutableStateFlow(OtpState("123456"))
}
