package by.overpass.mauth.feature.codes

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface CodesComponent {

    val state: StateFlow<CodesState>
}

class DefaultCodesComponent : CodesComponent {

    override val state: StateFlow<CodesState> =
        MutableStateFlow(CodesState("123456"))
}
