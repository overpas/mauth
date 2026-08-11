package by.overpas.mauth.feature.add.manual

data class AddManualState(
    val name: String = "",
    val issuer: String = "",
    val secret: String = "",
) {

    constructor(state: AddManualStore.State) : this(
        name = state.name,
        issuer = state.issuer,
        secret = state.secret,
    )
}
