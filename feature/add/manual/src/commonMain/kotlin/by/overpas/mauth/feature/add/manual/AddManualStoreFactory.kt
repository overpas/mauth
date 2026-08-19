package by.overpas.mauth.feature.add.manual

import com.arkivanov.mvikotlin.core.store.Store

fun interface AddManualStoreFactory {

    fun create(): Store<AddManualStore.Intent, AddManualStore.State, AddManualStore.Label>
}
