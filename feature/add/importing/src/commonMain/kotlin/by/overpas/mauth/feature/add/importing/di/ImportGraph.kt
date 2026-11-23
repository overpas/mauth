package by.overpas.mauth.feature.add.importing.di

import by.overpas.mauth.core.camera.access.CameraAccessBindings
import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.camera.access.CameraAccessRequests
import by.overpas.mauth.core.camera.access.CameraAccessStoreFactory
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportScannerComponent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStoreFactory
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = ImportScope::class,
    bindingContainers = [ImportBindings::class, CameraAccessBindings::class],
)
interface ImportGraph {

    val componentFactory: ImportComponent.Factory

    val scannerFactory: ImportScannerComponent.Factory

    val cameraAccessFactory: CameraAccessComponent.Factory

    val cameraAccessRequestsFactory: CameraAccessRequests.Factory

    val sessionStoreFactory: ImportSessionStoreFactory

    val cameraAccessStoreFactory: CameraAccessStoreFactory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: ImportAppDependencies,
            @Includes rootDependencies: ImportRootDependencies,
        ): ImportGraph
    }
}
