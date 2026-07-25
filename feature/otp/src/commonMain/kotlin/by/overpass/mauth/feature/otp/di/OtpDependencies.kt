package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.HotpConfig
import by.overpass.mauth.core.otp.OtpGenerator
import by.overpass.mauth.core.otp.di.Hotp
import com.arkivanov.mvikotlin.core.store.StoreFactory

interface OtpDependencies {

    val storeFactory: StoreFactory

    val otpDb: OtpDb

    @Hotp
    val hOtpGenerator: OtpGenerator<HotpConfig>
}
