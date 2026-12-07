package by.overpas.mauth.feature.edit

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.edit.di.EditAccountGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class EditAccountComponentRestoreTest {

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
    private val graph = createGraphFactory<EditAccountGraph.Factory>()
        .create(
            accountId = "github-id",
            dependencies = FakeEditAccountAppDependencies(
                mainDispatcher = testDispatcher,
                otpDb = otpDb,
            ),
            flowDependencies = FakeEditAccountFlowDependencies(),
        )
    private val stateKeeper = StateKeeperDispatcher()
    private val previous: EditAccountComponent by lazy {
        graph.componentFactory.create(
            DefaultComponentContext(
                lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                stateKeeper = stateKeeper,
            ),
        )
    }
    private val sut: EditAccountComponent by lazy {
        graph.componentFactory.create(
            DefaultComponentContext(
                lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                stateKeeper = StateKeeperDispatcher(stateKeeper.save()),
            ),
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
    fun `name, issuer and note are restored after process death`() =
        runTest(testDispatcher) {
            val expected = EditAccountState(
                name = "octo",
                issuer = "GitHub Inc",
                note = "home",
                isSaveEnabled = true,
            )
            previous.state.collectCurrentOnBackground()
            advanceUntilIdle()
            previous.onNameChanged("octo")
            previous.onIssuerChanged("GitHub Inc")
            previous.onNoteChanged("home")
            advanceUntilIdle()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the restored input stays when the stored values are read again`() =
        runTest(testDispatcher) {
            val expected = "octo"
            previous.state.collectCurrentOnBackground()
            advanceUntilIdle()
            previous.onNameChanged("octo")
            advanceUntilIdle()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val actual = sut.state.value.name

            assertEquals(expected, actual)
        }

    @Test
    fun `the save error is not restored after process death`() =
        runTest(testDispatcher) {
            val expected = EditAccountState(
                name = "octo",
                issuer = "GitHub",
                note = "work",
                saveErrorId = null,
                isSaveEnabled = true,
            )
            previous.state.collectCurrentOnBackground()
            advanceUntilIdle()
            previous.onNameChanged("octo")
            advanceUntilIdle()
            otpDb.rejectUpdates()
            previous.onSaveClick()
            advanceUntilIdle()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `the name error is not restored after process death`() =
        runTest(testDispatcher) {
            previous.state.collectCurrentOnBackground()
            advanceUntilIdle()
            previous.onNameChanged("")
            advanceUntilIdle()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val isNameErrorShown = sut.state.value.isNameErrorShown

            assertFalse(isNameErrorShown)
        }
}
