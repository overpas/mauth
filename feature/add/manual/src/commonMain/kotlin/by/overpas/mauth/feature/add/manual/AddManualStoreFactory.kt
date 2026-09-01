package by.overpas.mauth.feature.add.manual

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AddManualStoreFactory {

    fun create(): Store<AddManualStore.Intent, AddManualStore.State, AddManualStore.Label>
}
