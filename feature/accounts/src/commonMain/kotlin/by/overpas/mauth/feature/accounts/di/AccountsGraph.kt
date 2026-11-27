package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.camera.access.CameraAccessBindings
import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.camera.access.CameraAccessRequests
import by.overpas.mauth.core.camera.access.CameraAccessStoreFactory
import by.overpas.mauth.core.lock.confirmation.ConfirmationBindings
import by.overpas.mauth.core.lock.confirmation.ConfirmationComponent
import by.overpas.mauth.core.lock.confirmation.ConfirmationRequests
import by.overpas.mauth.core.lock.confirmation.ConfirmationStoreFactory
import by.overpas.mauth.feature.accounts.AccountsAddComponent
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsImageComponent
import by.overpas.mauth.feature.accounts.image.AccountImageStoreFactory
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStoreFactory
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(
    scope = AccountsScope::class,
    bindingContainers = [
        AccountsBindings::class,
        CameraAccessBindings::class,
        ConfirmationBindings::class,
    ],
)
interface AccountsGraph {

    val componentFactory: AccountsComponent.Factory

    val addFactory: AccountsAddComponent.Factory

    val imageFactory: AccountsImageComponent.Factory

    val cameraAccessFactory: CameraAccessComponent.Factory

    val cameraAccessRequestsFactory: CameraAccessRequests.Factory

    val cameraAccessStoreFactory: CameraAccessStoreFactory

    val confirmationFactory: ConfirmationComponent.Factory

    val confirmationRequestsFactory: ConfirmationRequests.Factory

    val confirmationStoreFactory: ConfirmationStoreFactory

    val imageStoreFactory: AccountImageStoreFactory

    val notificationStoreFactory: AccountNotificationStoreFactory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: AccountsAppDependencies,
            @Includes rootDependencies: AccountsRootDependencies,
        ): AccountsGraph
    }
}
