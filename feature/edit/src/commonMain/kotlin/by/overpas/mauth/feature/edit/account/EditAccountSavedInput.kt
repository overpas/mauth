package by.overpas.mauth.feature.edit.account

import kotlinx.serialization.Serializable

@Serializable
internal data class EditAccountSavedInput(
    val name: String,
    val issuer: String,
    val note: String,
) {

    constructor(state: EditAccountStore.State) : this(
        name = state.name,
        issuer = state.issuer,
        note = state.note,
    )
}
