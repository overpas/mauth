package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.lock.AppLockSwitch
import by.overpas.mauth.core.lock.screen.ScreenLock
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.SecureClipboard
import by.overpas.mauth.core.qrimage.QrImageReader
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface AccountsAppDependencies {

    val storeFactory: StoreFactory

    val otpDb: OtpDb

    val idGenerator: IdGenerator

    val qrImageReader: QrImageReader

    val otpGenerator: RefreshingOtpGenerator

    val secureClipboard: SecureClipboard

    val cameraAccess: CameraAccess

    val appLockSwitch: AppLockSwitch

    val screenLock: ScreenLock

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher
}
