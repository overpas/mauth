package by.overpas.mauth.feature.edit

import androidx.compose.runtime.Stable
import by.overpas.mauth.feature.edit.account.EditAccountStore

@Stable
data class EditAccountState(
    val name: String = "",
    val issuer: String = "",
    val note: String = "",
    val isNameErrorShown: Boolean = false,
    val saveErrorId: Int? = null,
    val isSaveEnabled: Boolean = false,
) {

    internal constructor(state: EditAccountStore.State) : this(
        name = state.name,
        issuer = state.issuer,
        note = state.note,
        isNameErrorShown = state.isNameErrorShown,
        saveErrorId = state.failedSaveCount.takeIf { count -> count > 0 },
        isSaveEnabled = state.isSaveEnabled,
    )
}
