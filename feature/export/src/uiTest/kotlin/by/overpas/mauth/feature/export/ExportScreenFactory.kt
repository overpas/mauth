package by.overpas.mauth.feature.export

import by.overpas.mauth.feature.export.di.ExportGraph
import by.overpas.mauth.feature.export.ui.ExportScreen
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore

class ExportScreenFactory(private val graph: ExportGraph) {

    fun create(componentContext: ComponentContext): ExportScreen {
        val sessionStore = componentContext.instanceKeeper.getStore {
            graph.sessionStoreFactory.create()
        }
        return ExportScreen(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                sessionStore = sessionStore,
            ),
        )
    }
}
