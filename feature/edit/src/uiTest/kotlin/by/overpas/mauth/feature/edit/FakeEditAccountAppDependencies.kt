package by.overpas.mauth.feature.edit

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.feature.edit.di.EditAccountAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeEditAccountAppDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val otpDb: OtpDb = FakeOtpDb(),
) : EditAccountAppDependencies
