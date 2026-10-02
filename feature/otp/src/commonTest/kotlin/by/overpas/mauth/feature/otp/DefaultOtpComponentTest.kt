package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.test.collectCurrentOnBackground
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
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
    private val deleteOtpState = MutableStateFlow<DeleteOtpStore.State>(DeleteOtpStore.State.Idle)
    private val graph = createDynamicGraphFactory<OtpGraph.Factory>(
        FakeBindings(
            storeFactory = storeFactory,
            state = OtpStore.State(listOf(OtpItem(id = "id", code = "123456"))),
            deleteOtpState = deleteOtpState,
        ),
    )
        .create(
            dependencies = FakeOtpDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
        )
    private val sut by lazy { graph.componentFactory.create(componentContext) }

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains otp from store`() =
        runTest(testDispatcher) {
            val expected = listOf(
                OtpState(emptyList()),
                OtpState(listOf(OtpItem(id = "id", code = "123456"))),
            )

            val actual = sut.state.collectCurrentOnBackground()

            assertEquals(expected, actual)
        }

    @Test
    fun `state contains menu otp id from delete store`() =
        runTest(testDispatcher) {
            deleteOtpState.value = DeleteOtpStore.State.Menu(otpId = "id")
            val expected = OtpState(
                otps = listOf(OtpItem(id = "id", code = "123456")),
                menuOtpId = "id",
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @Test
    fun `state shows delete confirmation from delete store`() =
        runTest(testDispatcher) {
            deleteOtpState.value = DeleteOtpStore.State.Confirmation(otpId = "id")
            val expected = OtpState(
                otps = listOf(OtpItem(id = "id", code = "123456")),
                isDeleteConfirmationShown = true,
            )

            val actual = sut.state.collectCurrentOnBackground().last()

            assertEquals(expected, actual)
        }

    @BindingContainer
    class FakeBindings(
        private val storeFactory: StoreFactory,
        private val state: OtpStore.State,
        private val deleteOtpState: StateFlow<DeleteOtpStore.State>,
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

        @Provides
        fun testDeleteOtpStoreFactory(): DeleteOtpStoreFactory =
            DeleteOtpStoreFactory {
                storeFactory.create(
                    name = "TestDeleteOtpStore",
                    initialState = deleteOtpState.value,
                    executorFactory = coroutineExecutorFactory { },
                )
            }
    }
}
