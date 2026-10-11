package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.statekeeper.SerializableContainer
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AddManualComponentRestoreTest {

    private val testDispatcher = StandardTestDispatcher()
    private val graph = createGraphFactory<AddManualGraph.Factory>()
        .create(
            dependencies = FakeAddManualAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
            rootDependencies = FakeAddManualRootDependencies(),
        )
    private val stateKeeper = StateKeeperDispatcher()
    private val previous: AddManualComponent by lazy {
        graph.componentFactory.create(
            DefaultComponentContext(
                lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                stateKeeper = stateKeeper,
            ),
        )
    }
    private var savedState: SerializableContainer? = null
    private val sut: AddManualComponent by lazy {
        graph.componentFactory.create(
            DefaultComponentContext(
                lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                stateKeeper = StateKeeperDispatcher(savedState),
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
    fun `input except the secret is restored after process death`() =
        runTest(testDispatcher) {
            val expected = AddManualState(
                name = "GitHub",
                issuer = "github.com",
                note = "work",
                areAdditionalPropertiesShown = true,
                type = OtpType.HOTP,
                hashingAlgorithm = HashingAlgorithm.SHA512,
                period = 60.seconds,
                counter = 5L,
                digits = 8,
            )
            previous.state.collectCurrentOnBackground()
            previous.onNameChanged("GitHub")
            previous.onIssuerChanged("github.com")
            previous.onNoteChanged("work")
            previous.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            previous.onAdditionalPropertiesClick()
            previous.onSelectType(OtpType.HOTP)
            previous.onSelectHashingAlgorithm(HashingAlgorithm.SHA512)
            previous.onDigitsChanged(8)
            previous.onPeriodChanged(60.seconds)
            previous.onCounterChanged(5L)
            advanceUntilIdle()
            savedState = stateKeeper.save()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `errors and the save error are not restored after process death`() =
        runTest(testDispatcher) {
            val expected = AddManualState()
            previous.state.collectCurrentOnBackground()
            previous.onNameChanged("")
            previous.onSecretChanged("Hello, World!")
            advanceUntilIdle()
            savedState = stateKeeper.save()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `secret is hidden after process death`() =
        runTest(testDispatcher) {
            previous.state.collectCurrentOnBackground()
            previous.onSecretRevealClick()
            advanceUntilIdle()
            val expected = true to false
            val isRevealedBefore = previous.state.value.isSecretRevealed
            savedState = stateKeeper.save()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val isRevealedAfter = sut.state.value.isSecretRevealed

            assertEquals(expected, isRevealedBefore to isRevealedAfter)
        }

    @Test
    fun `Save is disabled and the hint shows after process death`() =
        runTest(testDispatcher) {
            val expected = false to true
            previous.state.collectCurrentOnBackground()
            previous.onNameChanged("GitHub")
            previous.onSecretChanged("JBSWY3DPFQQHO33SNRSCC")
            advanceUntilIdle()
            savedState = stateKeeper.save()

            sut.state.collectCurrentOnBackground()
            advanceUntilIdle()
            val state = sut.state.value
            val actual = state.isSaveEnabled to state.isSaveHintShown

            assertEquals(expected, actual)
        }
}
