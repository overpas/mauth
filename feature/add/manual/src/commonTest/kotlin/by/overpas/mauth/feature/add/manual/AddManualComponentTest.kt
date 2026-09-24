package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AddManualComponentTest {

    private val componentContext = DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED))
    private val testDispatcher = StandardTestDispatcher()
    private val otpDb = FakeOtpDb()
    private val navigator = FakeAddManualNavigator()
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
                otpDb = otpDb,
            ),
            rootDependencies = FakeAddManualRootDependencies(
                addManualNavigator = navigator,
            ),
        )

    private val sut: AddManualComponent by lazy { graph.componentFactory.create(componentContext) }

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

        val actual = sut.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `name is updated`() =
        runTest(testDispatcher) {
            val expected = "name"
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("name")
            advanceUntilIdle()
            val actual = sut.state.value.name

            assertEquals(expected, actual)
        }

    @Test
    fun `issuer is updated`() =
        runTest(testDispatcher) {
            val expected = "issuer"
            sut.state.collectCurrentOnBackground()

            sut.onIssuerChanged("issuer")
            advanceUntilIdle()
            val actual = sut.state.value.issuer

            assertEquals(expected, actual)
        }

    @Test
    fun `note is updated`() =
        runTest(testDispatcher) {
            val expected = "note"
            sut.state.collectCurrentOnBackground()

            sut.onNoteChanged("note")
            advanceUntilIdle()
            val actual = sut.state.value.note

            assertEquals(expected, actual)
        }

    @Test
    fun `secret is updated`() =
        runTest(testDispatcher) {
            val expected = "secret"
            sut.state.collectCurrentOnBackground()

            sut.onSecretChanged("secret")
            advanceUntilIdle()
            val actual = sut.state.value.secret

            assertEquals(expected, actual)
        }

    @Test
    fun `additional fields are shown when additional properties clicked`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onAdditionalPropertiesClick()
            advanceUntilIdle()
            val areAdditionalPropertiesShown = sut.state.value.areAdditionalPropertiesShown

            assertEquals(true, areAdditionalPropertiesShown)
        }

    @Test
    fun `type is updated`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSelectType(OtpType.HOTP)
            advanceUntilIdle()
            val actual = sut.state.value.type

            assertEquals(OtpType.HOTP, actual)
        }

    @Test
    fun `hashing algorithm is updated`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSelectHashingAlgorithm(HashingAlgorithm.SHA256)
            advanceUntilIdle()
            val actual = sut.state.value.hashingAlgorithm

            assertEquals(HashingAlgorithm.SHA256, actual)
        }

    @Test
    fun `period is updated`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onPeriodChanged(60.seconds)
            advanceUntilIdle()
            val actual = sut.state.value.period

            assertEquals(60.seconds, actual)
        }

    @Test
    fun `counter is updated`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onCounterChanged(5L)
            advanceUntilIdle()
            val actual = sut.state.value.counter

            assertEquals(5L, actual)
        }

    @Test
    fun `digits is updated`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onDigitsChanged(8)
            advanceUntilIdle()
            val actual = sut.state.value.digits

            assertEquals(8, actual)
        }

    @Test
    fun `name error is set when name is empty`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("")
            advanceUntilIdle()
            val actual = sut.state.value.nameError

            assertEquals(NameError.Empty, actual)
        }

    @Test
    fun `name error is cleared when name becomes valid`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("")
            advanceUntilIdle()
            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            val actual = sut.state.value.nameError

            assertEquals(null, actual)
        }

    @Test
    fun `counter is emptied`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onCounterChanged(null)
            advanceUntilIdle()
            val actual = sut.state.value.counter

            assertEquals(null, actual)
        }

    @Test
    fun `counter error is set when counter is emptied`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onCounterChanged(null)
            advanceUntilIdle()
            val actual = sut.state.value.counterError

            assertEquals(CounterError.Empty, actual)
        }

    @Test
    fun `counter error is set when counter does not fit into Int`() =
        runTest(testDispatcher) {
            val expected = CounterError.OutOfRange(min = 0L, max = 2_147_483_647L)
            sut.state.collectCurrentOnBackground()

            sut.onCounterChanged(2_147_483_648L)
            advanceUntilIdle()
            val actual = sut.state.value.counterError

            assertEquals(expected, actual)
        }

    @Test
    fun `counter error is cleared when counter becomes valid`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onCounterChanged(2_147_483_648L)
            advanceUntilIdle()
            sut.onCounterChanged(5L)
            advanceUntilIdle()
            val actual = sut.state.value.counterError

            assertEquals(null, actual)
        }

    @Test
    fun `save is disabled initially`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertFalse(isSaveEnabled)
        }

    @Test
    fun `save is disabled when only name is entered`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertFalse(isSaveEnabled)
        }

    @Test
    fun `save is disabled when only secret is entered`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertFalse(isSaveEnabled)
        }

    @Test
    fun `save is disabled when secret is not a valid Base32 string`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            sut.onSecretChanged("Hello, World!")
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertFalse(isSaveEnabled)
        }

    @Test
    fun `save is enabled when name and valid secret are entered`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertTrue(isSaveEnabled)
        }

    @Test
    fun `save is disabled when HOTP counter is emptied`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            sut.onSelectType(OtpType.HOTP)
            advanceUntilIdle()
            sut.onCounterChanged(null)
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertFalse(isSaveEnabled)
        }

    @Test
    fun `save is enabled when TOTP is selected after HOTP counter was emptied`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            sut.onSelectType(OtpType.HOTP)
            advanceUntilIdle()
            sut.onCounterChanged(null)
            advanceUntilIdle()
            sut.onSelectType(OtpType.TOTP)
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertTrue(isSaveEnabled)
        }

    @Test
    fun `DB is not empty when save button is clicked`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
            advanceUntilIdle()
            val isDbEmpty = otpDb.otpInfos.isEmpty()

            assertFalse(isDbEmpty)
        }

    @Test
    fun `navigator is invoked when save button is clicked`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
            advanceUntilIdle()

            assertTrue(navigator.isNavigateToMainMenuCalled)
        }
}
