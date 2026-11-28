package by.overpas.mauth.feature.sync

import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncScreen
import com.arkivanov.decompose.ComponentContext

class GoogleDriveSyncScreenFactory(private val graph: GoogleDriveSyncGraph) {

    fun create(componentContext: ComponentContext): GoogleDriveSyncScreen =
        GoogleDriveSyncScreen(
            component = graph.componentFactory.create(componentContext),
        )
}
