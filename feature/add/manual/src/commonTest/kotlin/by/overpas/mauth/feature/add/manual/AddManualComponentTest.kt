package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AddManualComponentTest {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val testDispatcher = StandardTestDispatcher()
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
        )

    private val component: AddManualComponent by lazy { graph.componentFactory.create(componentContext) }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty`() {
        val expected = AddManualState()

        val actual = component.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `name is updated`() = runTest(testDispatcher) {
        val expected = "name"
        backgroundScope.launch { component.state.collect { } }
        runCurrent()

        component.onNameChanged("name")
        advanceUntilIdle()
        val actual = component.state.value.name

        assertEquals(expected, actual)
    }


    @Test
    fun `issuer is updated`() = runTest(testDispatcher) {
        val expected = "issuer"
        backgroundScope.launch { component.state.collect { } }
        runCurrent()

        component.onIssuerChanged("issuer")
        advanceUntilIdle()
        val actual = component.state.value.issuer

        assertEquals(expected, actual)
    }

    @Test
    fun `secret is updated`() = runTest(testDispatcher) {
        val expected = "secret"
        backgroundScope.launch { component.state.collect { } }
        runCurrent()

        component.onSecretChanged("secret")
        advanceUntilIdle()
        val actual = component.state.value.secret

        assertEquals(expected, actual)
    }

    @Test
    fun `additional fields are shown when additional properties clicked`() = runTest(testDispatcher) {
        backgroundScope.launch { component.state.collect { } }
        runCurrent()

        component.onAdditionalPropertiesClick()
        advanceUntilIdle()
        val actual = component.state.value.showAdditionalProperties

        assertEquals(true, actual)
    }

    @Test
    fun `type is updated`() = runTest(testDispatcher) {
        backgroundScope.launch { component.state.collect { } }
        runCurrent()

        component.onSelectType(OtpType.HOTP)
        advanceUntilIdle()
        val actual = component.state.value.type

        assertEquals(OtpType.HOTP, actual)
    }
}
