package by.overpas.mauth.feature.otp

import by.overpas.mauth.feature.otp.di.OtpGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createDynamicGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toCollection
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultOtpComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val storeFactory = DefaultStoreFactory()
    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val graph = createDynamicGraphFactory<OtpGraph.Factory>(
        FakeBindings(
            storeFactory = storeFactory,
            state = OtpStore.State("123456"),
        ),
    )
        .create(
            dependencies = FakeOtpDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
        )
    private val component by lazy { graph.componentFactory.create(componentContext) }

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains otp from store`() = runTest(testDispatcher) {
        val expected = listOf(OtpState(""), OtpState("123456"))

        val actual = mutableListOf<OtpState>()
        backgroundScope.launch {
            component.state.toCollection(actual)
        }
        runCurrent()

        assertEquals(expected, actual)
    }

    @BindingContainer
    class FakeBindings(
        private val storeFactory: StoreFactory,
        private val state: OtpStore.State,
    ) {

        @Provides
        fun testOtpStoreFactory(): OtpStoreFactory =
            OtpStoreFactory {
                storeFactory.create(
                    name = "TestOtpStore",
                    initialState = state,
                    executorFactory = coroutineExecutorFactory { },
                )
            }
    }
}
