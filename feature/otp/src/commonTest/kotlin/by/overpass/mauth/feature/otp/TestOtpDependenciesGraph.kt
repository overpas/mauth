package by.overpass.mauth.feature.otp

import by.overpass.mauth.core.arch.di.ComputationDispatcher
import by.overpass.mauth.core.arch.di.DispatcherProviders
import by.overpass.mauth.core.arch.di.MainDispatcher
import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.db.di.DbProviders
import by.overpass.mauth.feature.otp.di.OtpDependencies
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@DependencyGraph(
    scope = AppScope::class,
    excludes = [DbProviders::class, DispatcherProviders::class],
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
