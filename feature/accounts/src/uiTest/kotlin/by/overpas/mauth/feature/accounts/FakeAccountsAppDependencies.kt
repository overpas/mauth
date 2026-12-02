package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.lock.AppLockSwitch
import by.overpas.mauth.core.lock.screen.ScreenLock
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.SecureClipboard
import by.overpas.mauth.feature.accounts.di.AccountsAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeAccountsAppDependencies(
    override val otpDb: OtpDb = FakeOtpDb(),
    override val otpGenerator: RefreshingOtpGenerator = FakeOtpGenerator(),
    override val secureClipboard: SecureClipboard = FakeSecureClipboard(),
    override val cameraAccess: CameraAccess = FakeCameraAccess(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
) : AccountsAppDependencies {

    override val storeFactory: StoreFactory = DefaultStoreFactory()

    override val appLockSwitch: AppLockSwitch = FakeAppLockSwitch()

    override val screenLock: ScreenLock = FakeScreenLock()

    override val idGenerator: IdGenerator = FakeIdGenerator()

    override val qrImageReader: FakeQrImageReader = FakeQrImageReader()
}
