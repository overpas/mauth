package by.overpas.mauth.feature.edit

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.edit.di.EditAccountGraph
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
class EditAccountComponentTest {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val otpDb = FakeOtpDb(
        listOf(
            OtpInfo(
                id = "github-id",
                name = "octocat",
                issuer = "GitHub",
                note = "work",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1, 2, 3)),
                    period = 30.seconds,
                ),
            ),
        ),
    )
    private val navigator = FakeEditAccountNavigator()
    private val accountResults = FakeAccountResults()
    private val graph = createGraphFactory<EditAccountGraph.Factory>()
        .create(
            accountId = "github-id",
            dependencies = FakeEditAccountAppDependencies(
                mainDispatcher = testDispatcher,
                otpDb = otpDb,
            ),
            flowDependencies = FakeEditAccountFlowDependencies(
                editAccountNavigator = navigator,
                accountResults = accountResults,
            ),
        )

    private val sut: EditAccountComponent by lazy {
        graph.componentFactory.create(
            componentContext,
        )
    }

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
        val expected = EditAccountState()

        val actual = sut.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `state shows the stored values with Save disabled`() =
        runTest(testDispatcher) {
            val expected = EditAccountState(
                name = "octocat",
                issuer = "GitHub",
                note = "work",
            )
            sut.state.collectCurrentOnBackground()

            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `a changed name enables Save`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onNameChanged("octo")
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertTrue(isSaveEnabled)
        }

    @Test
    fun `typing the stored name back disables Save`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onNameChanged("octo")
            sut.onNameChanged("octocat")
            advanceUntilIdle()
            val isSaveEnabled = sut.state.value.isSaveEnabled

            assertFalse(isSaveEnabled)
        }

    @Test
    fun `a cleared name shows the name error and disables Save`() =
        runTest(testDispatcher) {
            val expected = true to false
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onNameChanged("")
            advanceUntilIdle()
            val actual = sut.state.value.let { state ->
                state.isNameErrorShown to state.isSaveEnabled
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `save posts the edited result and navigates back`() =
        runTest(testDispatcher) {
            val expected = listOf<AccountResult>(AccountResult.Edited("github-id")) to true
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onNameChanged("octo")
            advanceUntilIdle()
            sut.onSaveClick()
            advanceUntilIdle()
            val actual = accountResults.posted to navigator.isNavigateBackCalled

            assertEquals(expected, actual)
        }

    @Test
    fun `save of a removed account navigates back with no result`() =
        runTest(testDispatcher) {
            val expected = emptyList<AccountResult>() to true
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onNameChanged("octo")
            advanceUntilIdle()
            otpDb.removeAll()
            sut.onSaveClick()
            advanceUntilIdle()
            val actual = accountResults.posted to navigator.isNavigateBackCalled

            assertEquals(expected, actual)
        }

    @Test
    fun `a store failure shows the save error and keeps the input`() =
        runTest(testDispatcher) {
            val expected = EditAccountState(
                name = "octo",
                issuer = "GitHub",
                note = "work",
                saveErrorId = 1,
                isSaveEnabled = true,
            )
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onNameChanged("octo")
            advanceUntilIdle()
            otpDb.rejectUpdates()
            sut.onSaveClick()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `back navigates back with no result`() =
        runTest(testDispatcher) {
            val expected = emptyList<AccountResult>() to true
            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()

            sut.onBackClick()
            advanceUntilIdle()
            val actual = accountResults.posted to navigator.isNavigateBackCalled

            assertEquals(expected, actual)
        }
}
