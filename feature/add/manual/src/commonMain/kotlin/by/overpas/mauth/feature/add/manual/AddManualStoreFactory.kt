package by.overpas.mauth.feature.add.manual

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AddManualStoreFactory {

    fun create(
        savedInput: AddManualSavedInput?,
    ): Store<AddManualStore.Intent, AddManualStore.State, AddManualStore.Label>
}
