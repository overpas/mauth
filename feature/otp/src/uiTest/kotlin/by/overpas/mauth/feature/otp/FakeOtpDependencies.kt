package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.feature.otp.di.OtpDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeOtpDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val otpDb: OtpDb = FakeOtpDb(),
    override val otpGenerator: RefreshingOtpGenerator = FakeOtpGenerator(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
) : OtpDependencies
