package by.overpas.mauth.feature.add.scan.di

import by.overpas.mauth.feature.add.scan.ScanComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(scope = ScanScope::class, bindingContainers = [ScanBindings::class])
interface ScanGraph {

    val componentFactory: ScanComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: ScanAppDependencies,
            @Includes flowDependencies: ScanFlowDependencies,
        ): ScanGraph
    }
}
