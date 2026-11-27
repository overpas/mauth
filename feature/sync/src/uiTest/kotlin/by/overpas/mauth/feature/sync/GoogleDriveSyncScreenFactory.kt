package by.overpas.mauth.feature.sync

import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncScreen
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore

class GoogleDriveSyncScreenFactory(private val graph: GoogleDriveSyncGraph) {

    fun create(componentContext: ComponentContext): GoogleDriveSyncScreen {
        val confirmationStore = componentContext.instanceKeeper.getStore {
            graph.confirmationStoreFactory.create(autoInit = true)
        }
        return GoogleDriveSyncScreen(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                confirmationRequests =
                graph.confirmationRequestsFactory.create(store = confirmationStore),
            ),
        )
    }
}
