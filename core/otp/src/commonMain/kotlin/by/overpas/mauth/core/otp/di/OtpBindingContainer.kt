package by.overpas.mauth.core.otp.di

import by.overpas.mauth.core.otp.CommonOtpGenerator
import by.overpas.mauth.core.otp.DispatchingCommonOtpGenerator
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.HotpGenerator
import by.overpas.mauth.core.otp.OtpGenerator
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.TotpGenerator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlin.time.Instant

@BindingContainer
@ContributesTo(AppScope::class)
object OtpBindingContainer {

    @Hotp
    @Provides
    @SingleIn(AppScope::class)
    fun hOtpGenerator(): OtpGenerator<HotpConfig> =
        HotpGenerator()

    @Totp
    @Provides
    @SingleIn(AppScope::class)
    fun tOtpGenerator(
        @Hotp hOtpGenerator: OtpGenerator<HotpConfig>,
        currentTimeProvider: () -> Instant,
    ): OtpGenerator<TotpConfig> =
        TotpGenerator(
            hOtpGenerator = hOtpGenerator,
            currentTimeProvider = currentTimeProvider,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun commonOtpGenerator(
        @Hotp hOtpGenerator: OtpGenerator<HotpConfig>,
        @Totp tOtpGenerator: OtpGenerator<TotpConfig>,
    ): CommonOtpGenerator =
        DispatchingCommonOtpGenerator(
            hOtpGenerator = hOtpGenerator,
            tOtpGenerator = tOtpGenerator,
        )
}
