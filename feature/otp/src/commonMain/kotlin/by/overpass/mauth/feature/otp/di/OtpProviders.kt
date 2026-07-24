package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.db.OtpEntriesDb
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import by.overpass.mauth.core.otp.di.Hotp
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
        otpEntriesDb: OtpEntriesDb,
        @Hotp otpGenerator: OtpGenerator<HotpConfig>,
    ): OtpStore.Factory =
        OtpStore.Factory(
            storeFactory = storeFactory,
            otpEntriesDb = otpEntriesDb,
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
