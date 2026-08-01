package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.arch.mvi.ActionHandler
import by.overpass.mauth.feature.otp.ComputeOtpHandler
import by.overpass.mauth.feature.otp.DefaultOtpComponent
import by.overpass.mauth.feature.otp.OtpComponent
import by.overpass.mauth.feature.otp.OtpStore
import by.overpass.mauth.feature.otp.OtpStore.Action
import by.overpass.mauth.feature.otp.OtpStore.Message
import by.overpass.mauth.feature.otp.OtpStore.State
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(OtpScope::class)
internal object OtpProviders {

    @Provides
    fun otpComponent(
        componentContext: ComponentContext,
        otpStoreFactory: OtpStore.Factory,
    ): OtpComponent =
        DefaultOtpComponent(
            componentContext = componentContext,
            otpStoreFactory = otpStoreFactory,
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
