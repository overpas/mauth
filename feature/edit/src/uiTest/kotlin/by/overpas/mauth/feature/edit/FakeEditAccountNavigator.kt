package by.overpas.mauth.feature.edit

import kotlinx.coroutines.flow.MutableStateFlow

class FakeEditAccountNavigator : EditAccountNavigator {

    private val navigatedBack = MutableStateFlow(false)

    val isNavigateBackCalled: Boolean
        get() = navigatedBack.value

    override fun navigateBack() {
        navigatedBack.value = true
    }
}
