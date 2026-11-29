package by.overpas.mauth.main

import by.overpas.mauth.main.di.MainFlowGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultMainFlowComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val context = DefaultComponentContext(LifecycleRegistry())
    private val mainFlowGraph = createGraphFactory<MainFlowGraph.Factory>()
        .create(context, FakeMainFlowDependencies())

    private val sut by lazy {
        mainFlowGraph.mainFlowComponent
    }

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial child equals accounts`() {
        val actual = sut.stack.value
            .items
            .first()
            .instance

        assertIs<MainFlowComponent.Child.Accounts>(actual)
    }
}
