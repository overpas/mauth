package by.overpas.mauth.core.lock.confirmation

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultConfirmationComponentTest {

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `component made on a store with a pending request starts with the prompt requested`() {
        val store = DefaultStoreFactory().create(
            initialState = ConfirmationStore.State(requestKey = "export"),
            executorFactory = coroutineExecutorFactory<
                ConfirmationStore.Intent,
                Nothing,
                ConfirmationStore.State,
                ConfirmationStore.Message,
                ConfirmationStore.Label,
                > { },
            reducer = ConfirmationStore.reducer,
        )
        val sut = DefaultConfirmationComponent(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            store = store,
            computationDispatcher = UnconfinedTestDispatcher(),
        )
        val expected = ConfirmationState(isPromptRequested = true)

        val actual = sut.state.value

        assertEquals(expected, actual)
    }
}
