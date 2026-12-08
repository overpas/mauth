package by.overpas.mauth.feature.edit.account

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface EditAccountStoreFactory {

    fun create(
        savedInput: EditAccountSavedInput?,
    ): Store<EditAccountStore.Intent, EditAccountStore.State, EditAccountStore.Label>
}
