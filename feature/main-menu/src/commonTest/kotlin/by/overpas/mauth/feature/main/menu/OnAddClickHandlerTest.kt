package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnAddClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(Unit)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<Unit, Nothing, Nothing, MainMenuStore.Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val handler = OnAddClickHandler()

    @Test
    fun `OnNavigateToAddManually Label is published on OnAddClicked Intent`() =
        with(testSafeCoroutineExecutorScope) {
            handler.runWith(MainMenuStore.Intent.OnAddClicked)

            assertContains(publishedLabels, MainMenuStore.Label.OnNavigateToAddManually)
        }
}
