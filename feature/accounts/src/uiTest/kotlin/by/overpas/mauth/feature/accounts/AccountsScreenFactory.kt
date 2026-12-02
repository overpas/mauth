package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.ui.AccountsScreen
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore

class AccountsScreenFactory(private val graph: AccountsGraph) {

    fun create(componentContext: ComponentContext): AccountsScreen {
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
        return AccountsScreen(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                notificationStore = notificationStore,
                confirmationRequests = confirmationRequests,
            ),
            add = graph.addFactory.create(
                componentContext = componentContext.childContext(key = "add"),
                cameraAccessRequests = cameraAccessRequests,
                imageStore = imageStore,
            ),
            image = graph.imageFactory.create(
                componentContext = componentContext.childContext(key = "image"),
                store = imageStore,
                notificationStore = notificationStore,
            ),
            cameraAccess = graph.cameraAccessFactory.create(
                componentContext = componentContext.childContext(key = "cameraAccess"),
                store = cameraAccessStore,
            ),
        )
    }
}
