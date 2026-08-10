package by.overpas.mauth

import by.overpas.mauth.di.RootGraph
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
class DefaultRootComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val context = DefaultComponentContext(LifecycleRegistry())
    private val rootGraph = createGraphFactory<RootGraph.Factory>()
        .create(context, FakeRootDependencies())

    private val component by lazy {
        rootGraph.rootComponent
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
    fun `initial child equals main menu`() {
        val actual = component.stack.value
            .items
            .first()
            .instance

        assertIs<RootComponent.Child.MainMenu>(actual)
    }
}
