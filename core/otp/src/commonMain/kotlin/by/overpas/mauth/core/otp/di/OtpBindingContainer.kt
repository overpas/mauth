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
import by.overpas.mauth.core.otp.asCommon
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlin.random.Random
import kotlin.reflect.KClass
import kotlin.time.Instant

@BindingContainer
@ContributesTo(AppScope::class)
object OtpBindingContainer {

    @Hotp
    @Provides
    @SingleIn(AppScope::class)
    fun hotpGenerator(): OtpGenerator<HotpConfig> =
        HotpGenerator()

    @Totp
    @Provides
    @SingleIn(AppScope::class)
    fun totpGenerator(
        @Hotp hotpGenerator: OtpGenerator<HotpConfig>,
        currentTimeProvider: () -> Instant,
    ): OtpGenerator<TotpConfig> =
        TotpGenerator(
            hotpGenerator = hotpGenerator,
            currentTimeProvider = currentTimeProvider,
        )

    @Provides
    @IntoMap
    @ClassKey(HotpConfig::class)
    @SingleIn(AppScope::class)
    fun hotpConfigGenerator(
        @Hotp hotpGenerator: OtpGenerator<HotpConfig>,
    ): OtpGenerator<OtpConfig> =
        hotpGenerator.asCommon()

    @Provides
    @IntoMap
    @ClassKey(TotpConfig::class)
    @SingleIn(AppScope::class)
    fun totpConfigGenerator(
        @Totp totpGenerator: OtpGenerator<TotpConfig>,
    ): OtpGenerator<OtpConfig> =
        totpGenerator.asCommon()

    @Provides
    @SingleIn(AppScope::class)
    fun commonOtpGenerator(
        generators: Map<KClass<*>, OtpGenerator<OtpConfig>>,
    ): CommonOtpGenerator =
        DispatchingCommonOtpGenerator(
            generators = generators,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun refreshingOtpGenerator(
        otpGenerator: CommonOtpGenerator,
        currentTimeProvider: () -> Instant,
    ): RefreshingOtpGenerator =
        PeriodicRefreshingOtpGenerator(
            otpGenerator = otpGenerator,
            currentTimeProvider = currentTimeProvider,
        )

    @Provides
    fun googleMigrationEncoder(): GoogleMigrationEncoder =
        GoogleMigrationEncoder(batchIdSource = { Random.nextInt(1, Int.MAX_VALUE) })
}
