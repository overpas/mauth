package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.core.arch.instanceScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

interface MainMenuComponent {

    fun onAddClick()

    fun interface Factory {

        fun create(componentContext: ComponentContext): MainMenuComponent
    }
}

@AssistedInject
internal class DefaultMainMenuComponent(
    @Assisted componentContext: ComponentContext,
    private val mainMenuStoreFactory: MainMenuStoreFactory,
    private val navigator: MainMenuNavigator,
) : MainMenuComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        mainMenuStoreFactory.create()
    }

    init {
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: MainMenuStore.Label) {
        when (label) {
            MainMenuStore.Label.OnNavigateToAddManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    override fun onAddClick() {
        store.accept(MainMenuStore.Intent.OnAddClicked)
    }

    @AssistedFactory
    internal abstract class Factory : MainMenuComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultMainMenuComponent
    }
}

class PreviewMainMenuComponent : MainMenuComponent {

    override fun onAddClick() =
        Unit
}
