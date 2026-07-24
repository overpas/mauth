package by.overpass.mauth.feature.otp

import by.overpass.mauth.feature.otp.di.OtpDependencies
import by.overpass.mauth.feature.otp.di.OtpScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(OtpScope::class)
interface TestOtpGraph {

    fun inject(test: OtpStoreTest)

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: OtpDependencies,
        ): TestOtpGraph
    }
}
