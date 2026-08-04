package by.overpas.mauth.feature.otp.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.feature.otp.ComputeOtpHandler
import by.overpas.mauth.feature.otp.DefaultOtpComponent
import by.overpas.mauth.feature.otp.OtpComponent
import by.overpas.mauth.feature.otp.OtpStore.Action
import by.overpas.mauth.feature.otp.OtpStore.Message
import by.overpas.mauth.feature.otp.OtpStore.State
import by.overpas.mauth.feature.otp.OtpStoreFactory
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(OtpScope::class)
internal object OtpProviders {

    @Provides
    fun otpComponent(
        componentContext: ComponentContext,
        otpStoreFactory: OtpStoreFactory,
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): OtpComponent =
        DefaultOtpComponent(
            componentContext = componentContext,
            otpStoreFactory = otpStoreFactory,
            computationDispatcher = computationDispatcher,
        )
}

@BindingContainer
@ContributesTo(OtpScope::class)
internal abstract class OtpBindings {

    @Binds
    @IntoMap
    @ClassKey(Action.ComputeOtp::class)
    abstract val ComputeOtpHandler.bind: ActionHandler<State, Message, Action, Nothing, Action>
}
