package by.overpas.mauth.core.camera.access

import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(bindingContainers = [CameraAccessBindings::class])
internal interface TestCameraAccessGraph {

    val componentFactory: CameraAccessComponent.Factory

    val storeFactory: CameraAccessStoreFactory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(@Includes dependencies: TestCameraAccessDependencies): TestCameraAccessGraph
    }
}
