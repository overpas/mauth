package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.CommonOtpGenerator
import com.arkivanov.mvikotlin.core.store.StoreFactory

interface OtpDependencies {

    val storeFactory: StoreFactory

    val otpDb: OtpDb

    val otpGenerator: CommonOtpGenerator
}
