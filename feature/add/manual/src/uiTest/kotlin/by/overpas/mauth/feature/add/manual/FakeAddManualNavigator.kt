package by.overpas.mauth.feature.add.manual

import kotlinx.coroutines.flow.MutableStateFlow

class FakeAddManualNavigator : AddManualNavigator {

    private val navigatedBack = MutableStateFlow(false)

    val isNavigateBackCalled: Boolean
        get() = navigatedBack.value

    override fun navigateBack() {
        navigatedBack.value = true
    }
}
