package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.db.OtpEntriesDb
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import by.overpass.mauth.core.otp.di.Hotp
import com.arkivanov.mvikotlin.core.store.StoreFactory

interface OtpDependencies {

    val storeFactory: StoreFactory

    val otpEntriesDb: OtpEntriesDb

    @Hotp
    val hOtpGenerator: OtpGenerator<HotpConfig>
}
