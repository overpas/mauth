package by.overpas.mauth.feature.main.menu

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface MainMenuStoreFactory {

    fun create(): Store<MainMenuStore.Intent, Unit, MainMenuStore.Label>
}
