package by.overpas.mauth.feature.otp

import by.overpas.mauth.feature.otp.di.OtpDependencies
import by.overpas.mauth.feature.otp.di.OtpScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(OtpScope::class)
interface TestOtpGraph {

    fun inject(test: OtpStoreTest)

    fun inject(test: DeleteOtpStoreTest)

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(@Includes dependencies: OtpDependencies): TestOtpGraph
    }
}
