package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.arch.di.ComputationDispatcher
import by.overpass.mauth.core.arch.di.MainDispatcher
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
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(OtpScope::class)
internal object OtpProviders {

    @Provides
    @SingleIn(OtpScope::class)
    fun otpStoreFactory(
        storeFactory: StoreFactory,
        otpDb: OtpDb,
        otpGenerator: CommonOtpGenerator,
        @MainDispatcher mainDispatcher: CoroutineDispatcher,
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): OtpStore.Factory =
        OtpStore.Factory(
            storeFactory = storeFactory,
            otpDb = otpDb,
            otpGenerator = otpGenerator,
            mainDispatcher = mainDispatcher,
            computationDispatcher = computationDispatcher,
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
