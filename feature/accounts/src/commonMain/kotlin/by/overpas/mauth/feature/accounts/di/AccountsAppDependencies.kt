package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.SecureClipboard
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface AccountsAppDependencies {

    val storeFactory: StoreFactory

    val otpDb: OtpDb

    val otpGenerator: RefreshingOtpGenerator

    val secureClipboard: SecureClipboard

    val cameraAccess: CameraAccess

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher
}
