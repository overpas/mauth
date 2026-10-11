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
import kotlin.test.assertNull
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
    fun `name error is cleared when name is changed`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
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
    fun `no error and no notice are shown before the first save click`() =
        runTest(testDispatcher) {
            val expected = AddManualState(name = "", secret = "Hello, World!")
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("")
            sut.onSecretChanged("Hello, World!")
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `save click with empty form shows two errors and a notice with count two`() =
        runTest(testDispatcher) {
            val expected = AddManualState(
                nameError = NameError.Empty,
                secretError = SecretError.Empty,
                notice = AddManualNotice.InvalidFields(id = 1, count = 2),
            )
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `notice count follows the field errors`() =
        runTest(testDispatcher) {
            val expected = AddManualNotice.InvalidFields(id = 1, count = 1)
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
            advanceUntilIdle()
            sut.onNameChanged("GitHub")
            advanceUntilIdle()
            val actual = sut.state.value.notice

            assertEquals(expected, actual)
        }

    @Test
    fun `notice is null when no field error is left`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
            advanceUntilIdle()
            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            val actual = sut.state.value.notice

            assertNull(actual)
        }

    @Test
    fun `notice id grows on a second failed save click`() =
        runTest(testDispatcher) {
            val expected = AddManualNotice.InvalidFields(id = 2, count = 2)
            sut.state.collectCurrentOnBackground()

            sut.onSaveClick()
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            val actual = sut.state.value.notice

            assertEquals(expected, actual)
        }

    @Test
    fun `HOTP counter error opens additional properties and counts`() =
        runTest(testDispatcher) {
            val expected = AddManualState(
                name = "GitHub",
                secret = "JBSWY3DPFQQHO33SNRSCC",
                areAdditionalPropertiesShown = true,
                type = OtpType.HOTP,
                counter = null,
                counterError = CounterError.Empty,
                notice = AddManualNotice.InvalidFields(id = 1, count = 1),
            )
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            sut.onSelectType(OtpType.HOTP)
            sut.onCounterChanged(null)
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `counter error and notice are cleared when type changes to TOTP`() =
        runTest(testDispatcher) {
            val expected = AddManualState(
                name = "GitHub",
                secret = "JBSWY3DPFQQHO33SNRSCC",
                areAdditionalPropertiesShown = true,
                type = OtpType.TOTP,
                counter = null,
            )
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            sut.onSelectType(OtpType.HOTP)
            sut.onCounterChanged(null)
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            sut.onSelectType(OtpType.TOTP)
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `store error notice is shown when the insert fails`() =
        runTest(testDispatcher) {
            val expected = AddManualNotice.StoreError(id = 1)
            otpDb.insertFailure = IllegalStateException("disk full")
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            val actual = sut.state.value.notice

            assertEquals(expected, actual)
        }

    @Test
    fun `navigator is not invoked when the insert fails`() =
        runTest(testDispatcher) {
            otpDb.insertFailure = IllegalStateException("disk full")
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            val isNavigateBackCalled = navigator.isNavigateBackCalled

            assertFalse(isNavigateBackCalled)
        }

    @Test
    fun `DB is not empty when save button is clicked`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            val isDbEmpty = otpDb.otpInfos.isEmpty()

            assertFalse(isDbEmpty)
        }

    @Test
    fun `navigator is invoked when save button is clicked`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onNameChanged("GitHub")
            sut.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()

            assertTrue(navigator.isNavigateBackCalled)
        }

    @Test
    fun `navigator back is invoked on back click`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.onBackClick()
            advanceUntilIdle()

            assertTrue(navigator.isNavigateBackCalled)
        }
}
