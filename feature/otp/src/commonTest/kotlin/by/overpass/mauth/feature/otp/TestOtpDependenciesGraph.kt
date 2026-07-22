package by.overpass.mauth.feature.otp

import by.overpass.mauth.feature.otp.di.OtpDependencies
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph(AppScope::class)
interface TestOtpDependenciesGraph : OtpDependencies
