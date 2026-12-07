package by.overpas.mauth.main.di

import by.overpas.mauth.feature.accounts.di.AccountsAppDependencies
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import dev.zacsweers.metro.createGraphFactory

internal class AccountsChildBuilder(private val dependencies: AccountsAppDependencies) :
    MainFlowChildBuilder {

    override fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child {
        val graph = createGraphFactory<AccountsGraph.Factory>()
            .create(
                dependencies = dependencies,
                flowDependencies = mainFlowGraphProviders,
            )
        val cameraAccessStore = componentContext.instanceKeeper.getStore {
            graph.cameraAccessStoreFactory.create(autoInit = true)
        }
        val cameraAccessRequests =
            graph.cameraAccessRequestsFactory.create(store = cameraAccessStore)
        val confirmationStore = componentContext.instanceKeeper.getStore {
            graph.confirmationStoreFactory.create(autoInit = true)
        }
        val confirmationRequests =
            graph.confirmationRequestsFactory.create(store = confirmationStore)
        val imageStore = componentContext.instanceKeeper.getStore {
            graph.imageStoreFactory.create(autoInit = true)
        }
        val notificationStore = componentContext.instanceKeeper.getStore {
            graph.notificationStoreFactory.create(autoInit = true)
        }
        return MainFlowComponent.Child.Accounts(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = notificationStore,
                confirmationRequests = confirmationRequests,
            ),
            accountsAddComponent = graph.addFactory.create(
                componentContext = componentContext.childContext(key = "add"),
                cameraAccessRequests = cameraAccessRequests,
                imageStore = imageStore,
            ),
            accountsImageComponent = graph.imageFactory.create(
                componentContext = componentContext.childContext(key = "image"),
                store = imageStore,
                notificationStore = notificationStore,
            ),
            cameraAccessComponent = graph.cameraAccessFactory.create(
                componentContext = componentContext.childContext(key = "cameraAccess"),
                store = cameraAccessStore,
            ),
            confirmationComponent = graph.confirmationFactory.create(
                componentContext = componentContext.childContext(key = "confirmation"),
                store = confirmationStore,
            ),
        )
    }
}
