package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.instancekeeper.InstanceKeeperDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultGoogleDriveSyncConfirmationTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
    )

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `turning on asks for the confirmation before the sign in`() =
        runTest(testDispatcher) {
            val googleSignIn = FakeGoogleSignIn()
            val requests = FakeConfirmationRequests()
            val sut = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(googleSignIn = googleSignIn),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
                .componentFactory
                .create(componentContext, requests)
            val expected = listOf("sync-on") to emptyList<GoogleAccount?>()

            sut.onSwitchClick()
            val actual = requests.requestKeys.toList() to googleSignIn.hints.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `turning on signs in after the confirmation`() =
        runTest(testDispatcher) {
            val googleSignIn = FakeGoogleSignIn()
            val requests = FakeConfirmationRequests()
            val sut = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(googleSignIn = googleSignIn),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
                .componentFactory
                .create(componentContext, requests)
            val expected = listOf<GoogleAccount?>(null)

            sut.onSwitchClick()
            requests.confirm("sync-on")
            val actual = googleSignIn.hints.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `delete asks for the confirmation before the copy goes`() =
        runTest(testDispatcher) {
            val sync = FakeSync(account = GoogleAccount("me@example.com"))
            val eraser = FakeDriveBackupEraser(sync)
            val requests = FakeConfirmationRequests()
            val sut = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        sync = sync,
                        driveBackupEraser = eraser,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
                .componentFactory
                .create(componentContext, requests)
            val expected = listOf("sync-delete") to 0

            sut.onSwitchClick()
            sut.onDeleteBackupClick()
            sut.onDeleteConfirmClick()
            val actual = requests.requestKeys.toList() to eraser.deleteCount

            assertEquals(expected, actual)
        }

    @Test
    fun `delete erases the copy after the confirmation`() =
        runTest(testDispatcher) {
            val sync = FakeSync(account = GoogleAccount("me@example.com"))
            val eraser = FakeDriveBackupEraser(sync)
            val requests = FakeConfirmationRequests()
            val sut = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(
                        sync = sync,
                        driveBackupEraser = eraser,
                    ),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
                .componentFactory
                .create(componentContext, requests)
            val expected = 1

            sut.onSwitchClick()
            sut.onDeleteBackupClick()
            sut.onDeleteConfirmClick()
            requests.confirm("sync-delete")
            val actual = eraser.deleteCount

            assertEquals(expected, actual)
        }

    @Test
    fun `a confirmation after a recreation with the retained state signs in once`() =
        runTest(testDispatcher) {
            val googleSignIn = FakeGoogleSignIn()
            val requests = FakeConfirmationRequests()
            val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
                .create(
                    dependencies = FakeGoogleDriveSyncAppDependencies(googleSignIn = googleSignIn),
                    flowDependencies = FakeGoogleDriveSyncFlowDependencies(),
                )
            val instanceKeeper = InstanceKeeperDispatcher()
            val firstLifecycle = LifecycleRegistry(initialState = Lifecycle.State.RESUMED)
            graph.componentFactory.create(
                DefaultComponentContext(
                    lifecycle = firstLifecycle,
                    instanceKeeper = instanceKeeper,
                ),
                requests,
            )
            firstLifecycle.destroy()
            val sut = graph.componentFactory.create(
                DefaultComponentContext(
                    lifecycle = LifecycleRegistry(initialState = Lifecycle.State.RESUMED),
                    instanceKeeper = instanceKeeper,
                ),
                requests,
            )
            val expected = listOf<GoogleAccount?>(null) to listOf("sync-on")

            sut.onSwitchClick()
            requests.confirm("sync-on")
            val actual = googleSignIn.hints.toList() to requests.requestKeys.toList()

            assertEquals(expected, actual)
        }
}
