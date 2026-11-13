package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.image.ImageProblem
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
internal class DefaultAccountsComponentImageTest {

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onChooseImageClick()
            runCurrent()
            val isRequested = sut.state.value.isImagePickerRequested

            assertTrue(isRequested)
        }

    @Test
    fun `picker request is answered when no image is picked`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()
            sut.onChooseImageClick()
            runCurrent()

            sut.onImagePicked(null)
            runCurrent()
            val isRequested = sut.state.value.isImagePickerRequested

            assertFalse(isRequested)
        }

    @Test
    fun `picker request is answered when the picker launches`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()
            sut.onChooseImageClick()
            runCurrent()

            sut.onImageLaunch()
            runCurrent()
            val isRequested = sut.state.value.isImagePickerRequested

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = "test_id"
            sut.state.collectCurrentOnBackground()

            sut.onImagePicked(FakePickedImage())
            runCurrent()
            val actual = sut.state.value.markedAccountId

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = AccountsNotification.AccountAdded("test_id")
            sut.state.collectCurrentOnBackground()

            sut.onImagePicked(FakePickedImage())
            runCurrent()
            val actual = sut.state.value.notification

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = ImageProblem.NoCode
            sut.state.collectCurrentOnBackground()

            sut.onImagePicked(FakePickedImage())
            runCurrent()
            val actual = sut.state.value.imageProblem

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()
            sut.onImagePicked(FakePickedImage())
            runCurrent()

            sut.onImageProblemDismiss()
            runCurrent()
            val actual = sut.state.value.imageProblem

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            val expected = null to true
            sut.state.collectCurrentOnBackground()
            sut.onImagePicked(FakePickedImage())
            runCurrent()

            sut.onChooseAnotherImageClick()
            runCurrent()
            val actual = sut.state.value.imageProblem to sut.state.value.isImagePickerRequested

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onImagePicked(FakePickedImage())
            advanceTimeBy(1.seconds)
            val isShown = sut.state.value.isImageReadingShown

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
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onImagePicked(FakePickedImage())
            advanceTimeBy(200.milliseconds)
            firstGate.complete(Unit)
            runCurrent()
            dependencies.qrImageReader.gate = secondGate
            sut.onImagePicked(FakePickedImage())
            advanceTimeBy(200.milliseconds)
            val isShown = sut.state.value.isImageReadingShown

            assertFalse(isShown)
        }

    @Test
    fun `add menu stays closed while an image is read`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.gate = CompletableDeferred()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()
            sut.onImagePicked(FakePickedImage())
            runCurrent()

            sut.onNewAccountClick()
            runCurrent()
            val isMenuOpen = sut.state.value.isAddMenuOpen

            assertFalse(isMenuOpen)
        }

    @Test
    fun `add menu stays closed while an image is being read`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            dependencies.qrImageReader.gate = CompletableDeferred()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onImagePicked(FakePickedImage())
            runCurrent()
            sut.onNewAccountClick()
            runCurrent()
            val isOpen = sut.state.value.isAddMenuOpen

            assertFalse(isOpen)
        }

    @Test
    fun `second request waits until the open picker answers`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()
            sut.onChooseImageClick()
            runCurrent()
            sut.onImageLaunch()
            runCurrent()

            sut.onChooseImageClick()
            runCurrent()
            val isRequestedWhileOpen = sut.state.value.isImagePickerRequested
            sut.onImagePicked(null)
            sut.onChooseImageClick()
            runCurrent()
            val isRequestedAfterAnswer = sut.state.value.isImagePickerRequested

            assertEquals(false to true, isRequestedWhileOpen to isRequestedAfterAnswer)
        }
}
