package by.overpass.mauth.feature.otp.di

import by.overpass.mauth.core.arch.di.ComputationDispatcher
import by.overpass.mauth.core.arch.di.MainDispatcher
import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.otp.CommonOtpGenerator
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface OtpDependencies {

    val storeFactory: StoreFactory

    val otpDb: OtpDb

    val otpGenerator: CommonOtpGenerator

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher
}
