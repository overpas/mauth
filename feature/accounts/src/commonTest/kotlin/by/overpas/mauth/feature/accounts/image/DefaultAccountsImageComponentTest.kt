package by.overpas.mauth.feature.accounts.image

import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.AccountsScreenFactory
import by.overpas.mauth.feature.accounts.FakeAccountsAppDependencies
import by.overpas.mauth.feature.accounts.FakeAccountsRootDependencies
import by.overpas.mauth.feature.accounts.FakePickedImage
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultAccountsImageComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val githubText = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP&issuer=GitHub"

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `choose image click requests the picker`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()

            sut.add.onChooseImageClick()
            runCurrent()
            val isRequested = sut.image.state.value.isPickerRequested

            assertTrue(isRequested)
        }

    @Test
    fun `picker request is answered when no image is picked`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()
            sut.add.onChooseImageClick()
            runCurrent()

            sut.image.onPicked(null)
            runCurrent()
            val isRequested = sut.image.state.value.isPickerRequested

            assertFalse(isRequested)
        }

    @Test
    fun `picker request is answered when the picker launches`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()
            sut.add.onChooseImageClick()
            runCurrent()

            sut.image.onLaunch()
            runCurrent()
            val isRequested = sut.image.state.value.isPickerRequested

            assertFalse(isRequested)
        }

    @Test
    fun `added account is marked after an image is picked`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            val expected = "test_id"
            sut.component.state.collectCurrentOnBackground()

            sut.image.onPicked(FakePickedImage())
            runCurrent()
            val actual = sut.component.state.value.markedAccountId

            assertEquals(expected, actual)
        }

    @Test
    fun `account added notification is posted after an image is picked`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            val expected = AccountsNotification.AccountAdded("test_id")
            sut.component.state.collectCurrentOnBackground()

            sut.image.onPicked(FakePickedImage())
            runCurrent()
            val actual = sut.component.state.value.notification

            assertEquals(expected, actual)
        }

    @Test
    fun `picked image without a code shows the problem`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            val expected = ImageProblem.NoCode
            sut.image.state.collectCurrentOnBackground()

            sut.image.onPicked(FakePickedImage())
            runCurrent()
            val actual = sut.image.state.value.problem

            assertEquals(expected, actual)
        }

    @Test
    fun `problem goes away when it is dismissed`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()
            sut.image.onPicked(FakePickedImage())
            runCurrent()

            sut.image.onProblemDismiss()
            runCurrent()
            val actual = sut.image.state.value.problem

            assertNull(actual)
        }

    @Test
    fun `choose another image closes the problem and requests the picker`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            val expected = null to true
            sut.image.state.collectCurrentOnBackground()
            sut.image.onPicked(FakePickedImage())
            runCurrent()

            sut.image.onChooseAnotherClick()
            runCurrent()
            val actual = sut.image.state.value.problem to sut.image.state.value.isPickerRequested

            assertEquals(expected, actual)
        }

    @Test
    fun `reading that ends sooner than 300 ms is never shown`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()

            sut.image.onPicked(FakePickedImage())
            advanceTimeBy(1.seconds)
            val isShown = sut.image.state.value.isReadingShown

            assertFalse(isShown)
        }

    @Test
    fun `second reading is not shown by the timer of the first one`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            val firstGate = CompletableDeferred<Unit>()
            val secondGate = CompletableDeferred<Unit>()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            dependencies.qrImageReader.gate = firstGate
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()

            sut.image.onPicked(FakePickedImage())
            advanceTimeBy(200.milliseconds)
            firstGate.complete(Unit)
            runCurrent()
            dependencies.qrImageReader.gate = secondGate
            sut.image.onPicked(FakePickedImage())
            advanceTimeBy(200.milliseconds)
            val isShown = sut.image.state.value.isReadingShown

            assertFalse(isShown)
        }

    @Test
    fun `second request waits until the open picker answers`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.image.state.collectCurrentOnBackground()
            sut.add.onChooseImageClick()
            runCurrent()
            sut.image.onLaunch()
            runCurrent()

            sut.add.onChooseImageClick()
            runCurrent()
            val isRequestedWhileOpen = sut.image.state.value.isPickerRequested
            sut.image.onPicked(null)
            sut.add.onChooseImageClick()
            runCurrent()
            val isRequestedAfterAnswer = sut.image.state.value.isPickerRequested

            assertEquals(false to true, isRequestedWhileOpen to isRequestedAfterAnswer)
        }
}
