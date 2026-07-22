package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.feature.otp.DefaultOtpComponent
import by.overpass.mauth.feature.otp.OtpComponent
import by.overpass.mauth.feature.otp.OtpStore
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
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
