package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.CommonOtpGenerator
import by.overpass.mauth.feature.otp.DefaultOtpComponent
import by.overpass.mauth.feature.otp.OtpComponent
import by.overpass.mauth.feature.otp.OtpStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(OtpScope::class)
internal object OtpProviders {

    @Provides
    @SingleIn(OtpScope::class)
    fun otpStoreFactory(
        storeFactory: StoreFactory,
        otpDb: OtpDb,
        otpGenerator: CommonOtpGenerator,
    ): OtpStore.Factory =
        OtpStore.Factory(
            storeFactory = storeFactory,
            otpDb = otpDb,
            otpGenerator = otpGenerator,
        )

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
