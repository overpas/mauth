package by.overpas.mauth.feature.otp.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface OtpDependencies {

    val storeFactory: StoreFactory

    val otpDb: OtpDb

    val otpGenerator: RefreshingOtpGenerator

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher
}
