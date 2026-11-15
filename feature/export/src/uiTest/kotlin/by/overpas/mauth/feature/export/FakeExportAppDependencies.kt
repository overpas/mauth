package by.overpas.mauth.feature.export

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.di.ExportAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeExportAppDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
    override val otpDb: OtpDb = FakeOtpDb(),
    override val migrationEncoder: GoogleMigrationEncoder = GoogleMigrationEncoder(
        batchIdSource = { BATCH_ID },
    ),
) : ExportAppDependencies {

    private companion object {

        const val BATCH_ID = 4242
    }
}
