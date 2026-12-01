package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.core.lock.confirmation.ConfirmationBindings
import by.overpas.mauth.core.lock.confirmation.ConfirmationComponent
import by.overpas.mauth.core.lock.confirmation.ConfirmationRequests
import by.overpas.mauth.core.lock.confirmation.ConfirmationStoreFactory
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = GoogleDriveSyncScope::class,
    bindingContainers = [GoogleDriveSyncBindings::class, ConfirmationBindings::class],
)
interface GoogleDriveSyncGraph {

    val componentFactory: GoogleDriveSyncComponent.Factory

    val confirmationFactory: ConfirmationComponent.Factory

    val confirmationRequestsFactory: ConfirmationRequests.Factory

    val confirmationStoreFactory: ConfirmationStoreFactory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: GoogleDriveSyncAppDependencies,
            @Includes flowDependencies: GoogleDriveSyncFlowDependencies,
        ): GoogleDriveSyncGraph
    }
}
