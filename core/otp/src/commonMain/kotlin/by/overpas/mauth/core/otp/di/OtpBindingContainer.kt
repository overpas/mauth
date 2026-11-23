package by.overpas.mauth.core.otp.di

import by.overpas.mauth.core.otp.CommonOtpGenerator
import by.overpas.mauth.core.otp.DispatchingCommonOtpGenerator
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.HotpGenerator
import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.OtpGenerator
import by.overpas.mauth.core.otp.PeriodicRefreshingOtpGenerator
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.TotpGenerator
import by.overpas.mauth.core.otp.asOtpGenerator
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlin.random.Random

@BindingContainer
@ContributesTo(AppScope::class)
abstract class OtpBindingContainer {

    @Hotp
    @Binds
    internal abstract val HotpGenerator.bind: OtpGenerator<HotpConfig>

    @Totp
    @Binds
    internal abstract val TotpGenerator.bind: OtpGenerator<TotpConfig>

    @Binds
    internal abstract val DispatchingCommonOtpGenerator.bind: CommonOtpGenerator

    @Binds
    internal abstract val PeriodicRefreshingOtpGenerator.bind: RefreshingOtpGenerator

    companion object {

        @Provides
        @IntoMap
        @ClassKey(HotpConfig::class)
        @SingleIn(AppScope::class)
        fun hotpConfigGenerator(
            @Hotp hotpGenerator: OtpGenerator<HotpConfig>,
        ): OtpGenerator<OtpConfig> =
            hotpGenerator.asOtpGenerator()

        @Provides
        @IntoMap
        @ClassKey(TotpConfig::class)
        @SingleIn(AppScope::class)
        fun totpConfigGenerator(
            @Totp totpGenerator: OtpGenerator<TotpConfig>,
        ): OtpGenerator<OtpConfig> =
            totpGenerator.asOtpGenerator()

        @Provides
        fun googleMigrationEncoder(): GoogleMigrationEncoder =
            GoogleMigrationEncoder(batchIdSource = { Random.nextInt(1, Int.MAX_VALUE) })
    }
}
