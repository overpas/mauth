package by.overpas.mauth.feature.export.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface ExportAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher

    val otpDb: OtpDb

    val migrationEncoder: GoogleMigrationEncoder
}
