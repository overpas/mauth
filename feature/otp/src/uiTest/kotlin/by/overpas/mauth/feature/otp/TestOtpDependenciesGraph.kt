package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.DispatcherProviders
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.db.SqliteOtpDb
import by.overpas.mauth.core.db.di.DbProviders
import by.overpas.mauth.feature.otp.di.OtpDependencies
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@DependencyGraph(
    scope = AppScope::class,
    excludes = [DbProviders::class, DispatcherProviders::class, SqliteOtpDb::class],
)
internal interface TestOtpDependenciesGraph : OtpDependencies {

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Provides otpDb: OtpDb,
            @Provides @MainDispatcher mainDispatcher: CoroutineDispatcher,
            @Provides @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
        ): TestOtpDependenciesGraph
    }
}
