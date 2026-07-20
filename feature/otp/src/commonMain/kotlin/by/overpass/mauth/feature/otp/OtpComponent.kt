package by.overpass.mauth.feature.otp

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface OtpComponent {

    val state: StateFlow<OtpState>
}

class DefaultOtpComponent(
    componentContext: ComponentContext,
    storeFactory: StoreFactory = DefaultStoreFactory(),
) : OtpComponent, ComponentContext by componentContext {

    private val otpStore = instanceKeeper.getStore {
        storeFactory.create(
            name = "OtpStore",
            initialState = OtpStore.State(""),
            executorFactory = coroutineExecutorFactory {},
        )
    }

    override val state: StateFlow<OtpState> = // TODO
        MutableStateFlow(OtpState("123456"))
}
