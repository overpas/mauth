package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.feature.otp.DefaultOtpComponent
import by.overpass.mauth.feature.otp.OtpComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@ContributesTo(OtpScope::class)
interface OtpProviders {

    @Provides
    fun otpComponent(
        componentContext: ComponentContext,
        storeFactory: StoreFactory,
    ): OtpComponent =
        DefaultOtpComponent(
            componentContext = componentContext,
            storeFactory = storeFactory,
        )
}
